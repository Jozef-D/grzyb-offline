#!/usr/bin/env python3
"""Buduje app/src/main/assets/atlas/atlas.sqlite ze schematu wyeksportowanego przez Room."""
import json
import shutil
import sqlite3
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SCHEMA = ROOT / "app/schemas/com.example.grzyb_offline.data.atlas.AtlasDatabase/1.json"
SRC_IMG = ROOT / "atlas_src/img"          # tu wrzucasz zdjęcia: {gbifKey}_{n}.webp
OUT = ROOT / "app/src/main/assets/atlas"

# Dane PRZYKŁADOWE (klucze GBIF poglądowe) – docelowo wygeneruje je moduł M4
SPECIES = [
    dict(gbifKey=1111111, nameLat="Boletus edulis", namePl="borowik szlachetny",
         genus="Boletus", family="Boletaceae", category="jadalny",
         description="Kapelusz brązowy, rurki białe do oliwkowych, jasna siateczka na trzonie.",
         habitat="Lasy iglaste i liściaste.", monthFrom=6, monthTo=10),
    dict(gbifKey=2222222, nameLat="Tylopilus felleus", namePl="goryczak żółciowy",
         genus="Tylopilus", family="Boletaceae", category="niejadalny",
         description="Rurki różowiejące, ciemna siateczka na trzonie, bardzo gorzki.",
         habitat="Lasy iglaste.", monthFrom=7, monthTo=10),
    dict(gbifKey=3333333, nameLat="Boletus reticulatus", namePl="borowik usiatkowany",
         genus="Boletus", family="Boletaceae", category="jadalny",
         description="Matowy kapelusz, siateczka na całej długości trzonu.",
         habitat="Lasy liściaste.", monthFrom=5, monthTo=9),
    dict(gbifKey=4444444, nameLat="Amanita phalloides", namePl="muchomor sromotnikowy",
         genus="Amanita", family="Amanitaceae", category="smiertelnie_trujacy",
         description="Kapelusz oliwkowozielony, blaszki białe, pierścień, bulwa w pochwie.",
         habitat="Lasy liściaste.", monthFrom=7, monthTo=10),
]

LOOKALIKES = [  # zapisywane w obie strony
    (1111111, 2222222, "Goryczak ma różowiejące rurki i ciemną siateczkę na trzonie."),
    (1111111, 3333333, "Borowik usiatkowany ma siateczkę na całym trzonie."),
]


def create_schema(con, schema):
    for e in schema["entities"]:
        table = e["tableName"]
        con.execute(e["createSql"].replace("${TABLE_NAME}", table))
        for idx in e.get("indices", []):
            con.execute(idx["createSql"]
                        .replace("${TABLE_NAME}", table)
                        .replace("${INDEX_NAME}", idx["name"]))


def insert(con, table, row):
    cols = ", ".join(f"`{c}`" for c in row)
    params = ", ".join(f":{c}" for c in row)
    con.execute(f"INSERT INTO `{table}` ({cols}) VALUES ({params})", row)


def main():
    schema = json.loads(SCHEMA.read_text(encoding="utf-8"))["database"]

    if OUT.exists():
        shutil.rmtree(OUT)
    (OUT / "img").mkdir(parents=True)

    con = sqlite3.connect(OUT / "atlas.sqlite")
    con.execute("PRAGMA foreign_keys = ON")
    create_schema(con, schema)

    for s in SPECIES:
        insert(con, "species", s)

    for a, b, note in LOOKALIKES:
        insert(con, "lookalike", {"gbifKey": a, "lookalikeKey": b, "note": note})
        insert(con, "lookalike", {"gbifKey": b, "lookalikeKey": a, "note": note})

    for s in SPECIES:
        for src in sorted(SRC_IMG.glob(f"{s['gbifKey']}_*.webp")):
            shutil.copy(src, OUT / "img" / src.name)
            insert(con, "species_image", {
                "gbifKey": s["gbifKey"], "path": f"atlas/img/{src.name}",
                "author": "test", "license": None, "sourceUrl": None,
            })

    insert(con, "atlas_meta", {"metaKey": "version", "metaValue": "test-1"})
    insert(con, "atlas_meta", {"metaKey": "built", "metaValue": date.today().isoformat()})

    # MUSI być równe version w @Database, inaczej Room uzna plik za starą wersję
    con.execute(f"PRAGMA user_version = {schema['version']}")
    con.commit()
    con.execute("VACUUM")
    con.close()
    print("OK:", OUT / "atlas.sqlite")


if __name__ == "__main__":
    main()
