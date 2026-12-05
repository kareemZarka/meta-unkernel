#!/bin/bash
# Build an image of meta-unkernel in a Debian 13 container (Podman), with
# bitbake-setup's poky-wrynose and the Yocto Project sstate mirror.
# Usage: scripts/build.sh [image]      (default: core-image-minimal)
# WORK=<dir> sets the build directory (default: ../meta-unkernel-build).
set -euo pipefail
layer=$(cd "$(dirname "$0")/.." && pwd)
work=${WORK:-$layer/../meta-unkernel-build}
podman build -q -t meta-unkernel-builder "$layer/scripts" >/dev/null
mkdir -p "$work"
exec podman run --rm -i --userns=keep-id --security-opt label=disable \
  -v "$work:/work" -v "$layer:/meta-unkernel:ro" -w /work \
  meta-unkernel-builder bash -s -- "${1:-core-image-minimal}" <<'IN'
set -eo pipefail   # not -u: init-build-env reads unset variables
IMAGE=$1
[ -d bitbake ] || git clone -q --depth 1 https://git.openembedded.org/bitbake
B=/work/bitbake-builds/poky-wrynose/build
[ -f $B/conf/toolcfg.conf ] || ./bitbake/bin/bitbake-setup --setting default top-dir-prefix /work \
  init --non-interactive poky-wrynose poky-with-sstate machine/qemuarm64 distro/poky
cd $B && . ./init-build-env >/dev/null
grep -q meta-unkernel conf/bblayers.conf || bitbake-layers add-layer /meta-unkernel
grep -q machine/unkernel conf/toolcfg.conf || bitbake-config-build enable-fragment machine/unkernel
grep -q rm_work conf/local.conf || echo 'INHERIT += "rm_work"' >> conf/local.conf
time bitbake "$IMAGE"
ls -l tmp/deploy/images/unkernel/ | grep -e ext4 -e erofs
IN
