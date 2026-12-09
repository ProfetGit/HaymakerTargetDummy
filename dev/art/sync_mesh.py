"""Copies the generated layer definition into client/DummyMesh.java (keeps that file's header)."""
from pathlib import Path

HERE = Path(__file__).parent
java = HERE.parent.parent / "src/main/java/io/github/profetgit/whimsydummy/client/DummyMesh.java"
head = java.read_text().split("    static LayerDefinition create()")[0]
body = (HERE / "out/DummyMesh.java.txt").read_text().split("static LayerDefinition create() {\n", 1)[1]
java.write_text(head + "    static LayerDefinition create() {\n" + body.rstrip()[:-1].rstrip() + "\n    }\n}\n")
print("synced", java.name)
