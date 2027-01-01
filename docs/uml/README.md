# UML diagrams (PlantUML sources + rendered PNG)

| Diagram | Source |
|---|---|
| Class diagram (all classes of the final code) | `class-diagram.puml` (also `class-diagram.svg` for zooming) |
| Object diagram | `object-diagram.puml` |
| Activity diagrams | `activity-main-menu.puml`, `activity-add-task.puml`, `activity-edit-task.puml` |
| Component diagram | `component-diagram.puml` |
| Deployment diagram | `deployment-diagram.puml` |
| Sequence diagrams (bonus) | `sequence-edit-task.puml`, `sequence-login.puml` |

Render again with: `java -jar plantuml.jar -tpng docs/uml/*.puml` (Graphviz needed for class, object, component and deployment diagrams).
