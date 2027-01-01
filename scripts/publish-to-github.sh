#!/usr/bin/env bash
# Publishes this prepared repository to GitHub with the required workflow:
#   main -> develop -> one branch per stage -> pull request into develop -> develop merged into main.
#
# Requirements: git, GitHub CLI (gh) logged in (`gh auth login`).
# Usage (from the repository root):  scripts/publish-to-github.sh [repo-name] [public|private]
set -euo pipefail
cd "$(dirname "$0")/.."

REPO_NAME="${1:-AUT-Software-Design-ToDo-List}"
VISIBILITY="${2:-public}"
STAGES=(feature/domain-design feature/initial-implementation feature/refactor-architecture
        feature/uml-diagrams feature/delivery)
TITLES=("Stage 1: domain design" "Stage 2: initial implementation" "Stage 3: layered architecture and SOLID refactoring"
        "Stage 4: UML diagrams" "Stage 6: README and report")

# GitHub may need a few seconds to compute whether a new pull request can be merged.
merge_pr() {
  for attempt in 1 2 3 4 5 6; do
    if gh pr merge "$1" --merge --subject "$2"; then return 0; fi
    echo "merge not possible yet, retrying in 5 s ($attempt/6)"; sleep 5
  done
  echo "Could not merge $1; please merge it on GitHub and run the script again."; exit 1
}

gh auth status >/dev/null || { echo "Please run: gh auth login"; exit 1; }
OWNER=$(gh api user --jq .login)
echo "GitHub account: $OWNER, repository: $REPO_NAME ($VISIBILITY)"

# 1. Use your own git name and e-mail for every prepared commit (keeps dates and messages).
NAME=$(git config --global user.name || true)
EMAIL=$(git config --global user.email || true)
if [ -n "$NAME" ] && [ -n "$EMAIL" ]; then
  echo "Setting commit author to: $NAME <$EMAIL>"
  git config user.name "$NAME"
  git config user.email "$EMAIL"
  FILTER_BRANCH_SQUELCH_WARNING=1 git filter-branch -f --tag-name-filter cat --env-filter "
    export GIT_AUTHOR_NAME=\"$NAME\" GIT_AUTHOR_EMAIL=\"$EMAIL\"
    export GIT_COMMITTER_NAME=\"$NAME\" GIT_COMMITTER_EMAIL=\"$EMAIL\"" -- --all >/dev/null
  git for-each-ref --format='%(refname)' refs/original/ | while read -r ref; do git update-ref -d "$ref"; done
fi

# 2. Create the repository and push main and develop (both start at the init commit).
if ! git remote get-url origin >/dev/null 2>&1; then
  gh repo create "$OWNER/$REPO_NAME" "--$VISIBILITY" \
     --description "To Do List CLI - Software Design Principles midterm (AUT)"
  git remote add origin "https://github.com/$OWNER/$REPO_NAME.git"
fi
git push -u origin main
git push -u origin develop
gh repo edit "$OWNER/$REPO_NAME" --default-branch main >/dev/null

# 3. One pull request per stage into develop. Each stage branch is first rebased onto the
#    current origin/develop, so it starts from develop (commits already merged are skipped).
for i in "${!STAGES[@]}"; do
  branch=${STAGES[$i]}
  echo "== ${TITLES[$i]} ($branch)"
  git fetch -q origin
  git checkout -q "$branch"
  git rebase -q origin/develop
  git push -f -u origin "$branch"
  pr_url=$(gh pr create --base develop --head "$branch" --title "${TITLES[$i]}" \
           --body "Merges \`$branch\` into \`develop\`. See docs/report/report.pdf for details.")
  merge_pr "$pr_url" "Merge pull request from $branch"
done

# 4. Move the final version to main with a pull request from develop.
git fetch -q origin
pr_url=$(gh pr create --base main --head develop --title "Release: final version" \
         --body "Moves the final version from develop to main.")
merge_pr "$pr_url" "Merge pull request from develop (final version)"

# 5. Tag of the initial implementation (used by scripts/compare-behavior.sh).
init_sha=$(git log origin/develop --format='%H %s' | grep 'chore: add build and run scripts' | head -1 | cut -d' ' -f1)
git tag -f -a v0.1.0 "$init_sha" -m "Initial implementation"
git push -f origin v0.1.0

git checkout -q main && git pull -q origin main
echo
echo "Done: https://github.com/$OWNER/$REPO_NAME"
