#!/bin/sh
# Plays the same scenarios on the version before the redesign and on the one after it, and
# compares what the screen showed, story by story. Screens were added later, so both sides
# are tags; ScenarioTest checks the current code.
#
# Run from the project root:  sh tools/compare_behaviour.sh
# Exit code 0 means every transcript is identical.
set -eu

# v1-initial with its texts in English and nothing else changed
BEFORE=v1-initial-en
# the finished redesign, before the menu was split into screens
AFTER=v2-layered
WORK=.behaviour-check
SCENARIOS=$PWD/$WORK/after/src/test/resources/scenarios

for side in before after; do
    git worktree remove --force "$WORK/$side" 2>/dev/null || true
done
git worktree prune
rm -rf "$WORK"
git worktree add --quiet --detach "$WORK/before" "$BEFORE"
git worktree add --quiet --detach "$WORK/after" "$AFTER"
trap 'git worktree remove --force "$WORK/before"; git worktree remove --force "$WORK/after"' EXIT

# Compiles one version and records all its transcripts.
record() {
    (cd "$1" && mvn -q test-compile)
    java -cp "$1/target/classes:$1/target/test-classes" \
        ir.aut.todo.ScenarioRunner "$SCENARIOS" "$2"
}

# The two versions share no files, so they run side by side.
record "$WORK/before" "$WORK/out-before" & before=$!
record "$WORK/after" "$WORK/out-after" & after=$!
wait $before
wait $after

status=0
printf '%-22s %8s  %s\n' scenario lines result
for expected in "$WORK"/out-before/*.expected; do
    name=$(basename "$expected" .expected)
    lines=$(wc -l < "$expected" | tr -d ' ')
    if cmp -s "$expected" "$WORK/out-after/$name.expected"; then
        printf '%-22s %8s  identical\n' "$name" "$lines"
    else
        printf '%-22s %8s  DIFFERENT\n' "$name" "$lines"
        diff "$expected" "$WORK/out-after/$name.expected" || true
        status=1
    fi
done
exit $status
