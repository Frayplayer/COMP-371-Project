# Diagram source and exports

The `.mmd` files are editable Mermaid sources. Same-named `.svg` files are the rendered, standalone figures embedded by `PROJECT-DOCUMENTATION.md`.

The final documentation covers the domain model, implementation class diagram, booking sequence, reservation lifecycle, booking activity workflow, and package architecture. If a design or implementation changes, update the relevant source and SVG together, then keep the figures and descriptions in the final documentation aligned.

The diagrams intentionally reflect current implementation boundaries: student IDs are labels rather than authenticated entities; checked-in reservations become `COMPLETED` at or after their scheduled end when a relevant service operation loads them (no background scheduler); the MongoDB adapter performs a read/check/save flow without transactional protection against concurrent booking races.
