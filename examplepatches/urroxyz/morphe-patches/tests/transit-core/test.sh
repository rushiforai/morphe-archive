#!/bin/sh
set -eu
cd "$(dirname "$0")"
rm -rf build
mkdir -p build
source=../../extensions/extension/src/main/java/xyz/urro/transit
javac -d build "$source/GoInstruction.java" "$source/GoVehicleState.java" "$source/ReminderFormatter.java" test/xyz/urro/transit/*.java
for test in CoreTest GoInstructionTest GoVehicleStateTest; do
 java -cp build "xyz.urro.transit.$test"
done
