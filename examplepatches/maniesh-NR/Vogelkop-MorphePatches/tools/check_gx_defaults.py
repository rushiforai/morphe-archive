"""Check live GX preferences with JDK 21 and the patch build's dexlib2 classpath.

Pass --classpath or set DEXLIB_CLASSPATH to the smali dexlib2 jar and its
runtime dependencies. The source launcher keeps build output out of the repo.
"""
import argparse
import os
from pathlib import Path
import subprocess


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("original", type=Path)
    parser.add_argument("candidate", type=Path)
    parser.add_argument("--classpath", default=os.getenv("DEXLIB_CLASSPATH"))
    args = parser.parse_args()
    if not args.classpath:
        parser.error("Pass --classpath or set DEXLIB_CLASSPATH")
    source = Path(__file__).with_name("GxReadback.java")
    subprocess.run(["java", "-Xmx2g", "-cp", args.classpath, str(source),
                    str(args.original.resolve()), str(args.candidate.resolve())], check=True)


if __name__ == "__main__":
    main()
