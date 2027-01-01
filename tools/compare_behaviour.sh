#!/bin/sh
# Plays the same scenarios on the version before the redesign and on the current one, and
# compares what the screen showed, story by story.
#
# Run from the project root:  sh tools/compare_behaviour.sh
# Exit code 0 means every transcript is identical.
set -eu

# v1-initial with its texts in English and nothing else changed
BEFORE=v1-initial-en
WORK=.behaviour-check
SCENARIOS=$PWD/src/test/resources/scenarios

git worktree remove --force "$WORK/before" 2>/dev/null || true
git worktree prune
rm -rf "$WORK"
git worktree add --quiet --detach "$WORK/before" "$BEFORE"
trap 'git worktree remove --force "$WORK/before"' EXIT

# Compiles one version and records all its transcripts.
record() {
    (cd "$1" && mvn -q test-compile)
    java -cp "$1/target/classes:$1/target/test-classes" \
        ir.aut.todo.ScenarioRunner "$SCENARIOS" "$2"
}

# The two versions share no files, so they run side by side.
record "$WORK/before" "$WORK/out-before" & before=$!
record . "$WORK/out-after" & after=$!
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
