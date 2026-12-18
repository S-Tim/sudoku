#!/usr/bin/env bash
# Run in a fresh Actions checkout with full history. All changes stay local until the build passes.
set -euo pipefail

fail() { echo "::error::$1" >&2; exit 1; }

validate_version() {
  local number='(0|[1-9][0-9]*)'
  [[ $1 =~ ^$number\.$number\.$number$ ]] || fail "Expected a version like 1.2.3"
}

require_newer() {
  [[ $1 != "$2" ]] && printf '%s\n' "$2" "$1" | sort -V -C ||
    fail "$1 must be greater than $2"
}

set_version() {
  sed -i.bak "s/^version=.*/version=$1/" gradle.properties
  rm gradle.properties.bak
  grep -Fxq "version=$1" gradle.properties || fail "Missing version in gradle.properties"
  git add gradle.properties
}

validate_version "$VERSION"
tag="v$VERSION"
main=$(git rev-parse origin/main)
develop=$(git rev-parse --verify origin/develop) || fail "Create and push develop first"

# Resume publication after an atomic push succeeded but GitHub Releases failed.
if git show-ref --verify --quiet "refs/tags/$tag"; then
  [[ $(git rev-parse "$tag^{commit}") == "$main" ]] &&
    git show "$main:gradle.properties" | grep -Fxq "version=$VERSION" ||
    fail "Tag $tag already exists and does not match the current main release"
  git switch --detach "$tag"
  exit 0
fi

git merge-base --is-ancestor "$main" "$develop" || fail "Merge main into develop first"
current=$(git show "$main:gradle.properties" | sed -n 's/^version=//p')
validate_version "${current%-SNAPSHOT}"
if [[ $current != *-SNAPSHOT ]]; then
  require_newer "$VERSION" "$current"
fi

if [[ -z ${NEXT_VERSION:-} ]]; then
  NEXT_VERSION="${VERSION%.*}.$((${VERSION##*.} + 1))"
fi
validate_version "$NEXT_VERSION"
require_newer "$NEXT_VERSION" "$VERSION"

git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"

git switch --detach "$main"
git merge --no-ff --no-commit "$develop"
set_version "$VERSION"
git commit -m "Release $VERSION"
git tag -a "$tag" -m "Release $VERSION"

# The release now descends from develop, so the snapshot is a fast-forward.
set_version "$NEXT_VERSION-SNAPSHOT"
git commit -m "Start $NEXT_VERSION-SNAPSHOT development"
git branch release-development HEAD
git switch --detach "$tag"
echo "push=true" >> "$GITHUB_OUTPUT"
