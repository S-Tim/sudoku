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
# main normally contains a snapshot, so compare against released versions.
latest=$(git tag --merged "$main" --sort=-version:refname |
  sed -En '/^v[0-9]+\.[0-9]+\.[0-9]+$/p' | sed -n '1p')

# Resume publication after an atomic push succeeded but GitHub Releases failed.
if git show-ref --verify --quiet "refs/tags/$tag"; then
  [[ $tag == "$latest" ]] &&
    git show "$tag:gradle.properties" | grep -Fxq "version=$VERSION" ||
    fail "Tag $tag already exists and does not match the latest release on main"
  git switch --detach "$tag"
  exit 0
fi

if [[ -n $latest ]]; then
  require_newer "$VERSION" "${latest#v}"
fi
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

git switch main
[[ $(git rev-parse HEAD) == "$main" ]] || fail "Local main must match origin/main"
set_version "$VERSION"
git commit -m "Release $VERSION"
git tag -a "$tag" -m "Release $VERSION"

# Push the snapshot commit after testing its tagged parent.
set_version "$NEXT_VERSION-SNAPSHOT"
git commit -m "Start $NEXT_VERSION-SNAPSHOT development"
git switch --detach "$tag"
echo "push=true" >> "$GITHUB_OUTPUT"
