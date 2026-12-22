"""Compile the existing pure Java policy tests against the actual Lit sources."""
from pathlib import Path
import re
import subprocess
import tempfile

source=Path("extensions/extension/src/main/java/dev/vtsal/blinkitlit/extension")
classes=("OsmGeometry","HistoryHintPolicy","CartValuePolicy","SpendingLedger",
         "HistorySyncPolicy","HistoryFailure","OrderCardPolicy","OrderCardReader",
         "SpendingPresentation","SpendingCalendar","ShoppingHabits","IconChoicePolicy","DeliveryPromotionPolicy","AmoledPalette")
with tempfile.TemporaryDirectory(prefix="lit-runtime-") as directory:
    temp=Path(directory)
    tests=[]
    for original in sorted(Path("tests").glob("*Test.java")):
        text=original.read_text().replace("dev.vtsal.blinkit.extension","dev.vtsal.blinkitlit.extension")
        path=temp/original.name
        path.write_text(text)
        package=re.search(r"^package ([\w.]+);",text,re.M)
        tests.append((path,(package.group(1)+"." if package else "")+path.stem))
    assert len(tests)==14, "Unexpected policy test inventory"
    fixtures=list(Path("tests/order-card-fixtures").rglob("*.java"))+list(Path("tests/retrofit2").rglob("*.java"))
    subprocess.run(["javac","-d",str(temp),*[str(source/(name+".java")) for name in classes],
                    *map(str,fixtures),*[str(path) for path,_ in tests]],check=True)
    for _,name in tests:
        print("Lit policy:",name,flush=True)
        subprocess.run(["java","-cp",str(temp),name],check=True)
print("All 14 Lit runtime policy tests passed")
