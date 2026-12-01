# advent-of-code-2026

Link: https://adventofcode.com/2026/

Made without coding agents.

Run:
```sh
    ./run.sh -k TEST -d 01            # run day 1 on test data
    ./run.sh -k CHALLENGE -d 01       # run day 1 challenge
    ./run.sh -k TEST -d 01 -p SECOND  # run day 1 only part 2
    ./run.sh -k TEST                  # run all days on test data
```
`run.sh` builds via Gradle (`./gradlew installDist`) and runs the result. Alternatively:
```sh
    ./gradlew run --args="-k TEST -d 01"
```
Requires JDK 25 (Gradle toolchain will auto-provision it if missing).
