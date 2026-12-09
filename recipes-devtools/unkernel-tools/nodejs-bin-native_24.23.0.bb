SUMMARY = "Node.js (upstream release binary), for unkernel's build tools"
HOMEPAGE = "https://nodejs.org"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=7294dcbaf2f28a514311606a1daa5df3"

# The build host's tarball: x86_64 or aarch64 Linux.
NODE_ARCH = "${@{'x86_64': 'x64', 'aarch64': 'arm64'}.get(d.getVar('BUILD_ARCH'), 'unsupported')}"
SRC_URI = "https://nodejs.org/dist/v${PV}/node-v${PV}-linux-${NODE_ARCH}.tar.xz;name=${BUILD_ARCH}"
SRC_URI[x86_64.sha256sum] = "2fc22187ff0f84142061112bb34fa8e1f5161172f0735b8aa98ba45917fa2369"
SRC_URI[aarch64.sha256sum] = "2887a787e600588c0bac69748f8544b5627aff1e6957634225e6f59940297d7b"
S = "${UNPACKDIR}/node-v${PV}-linux-${NODE_ARCH}"

# Only the node binary is installed: unkernel's tools need nothing else (no npm).
COMPATIBLE_HOST = "(x86_64|aarch64).*-linux"
inherit native
INHIBIT_SYSROOT_STRIP = "1"
do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
	install -D -m 0755 ${S}/bin/node ${D}${bindir}/node
}
