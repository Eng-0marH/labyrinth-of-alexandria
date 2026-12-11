# UML diagrams

The editable source is `render_uml.py`. It draws the diagrams with matplotlib and exports each one as PNG and PDF:

```powershell
python docs/uml/render_uml.py
```

| File | Diagram | Required by the PDF? |
|---|---|---|
| `01-use-case` | Use-case diagram | Yes (+ `01-use-case-description.md` for the text) |
| `02-sequence-start-game` | Start a game across the layers | Yes |
| `03-sequence-move` | Move, life loss and HUD update | Yes |
| `04-class-diagram` | Domain class diagram | No, but strongly recommended |

The older `.xml` files are draw.io sources from an earlier version and are kept for reference only.
