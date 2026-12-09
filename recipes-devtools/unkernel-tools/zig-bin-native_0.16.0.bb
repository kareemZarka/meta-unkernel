SUMMARY = "Zig compiler (upstream release binary), for unkernel's kwemu"
HOMEPAGE = "https://ziglang.org"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=d934d7758eb646c9c6a2162d88427689"

# The build host's tarball: x86_64 or aarch64 Linux.
SRC_URI = "https://ziglang.org/download/${PV}/zig-${BUILD_ARCH}-linux-${PV}.tar.xz;name=${BUILD_ARCH}"
SRC_URI[x86_64.sha256sum] = "70e49664a74374b48b51e6f3fdfbf437f6395d42509050588bd49abe52ba3d00"
SRC_URI[aarch64.sha256sum] = "ea4b09bfb22ec6f6c6ceac57ab63efb6b46e17ab08d21f69f3a48b38e1534f17"
S = "${UNPACKDIR}/zig-${BUILD_ARCH}-linux-${PV}"

COMPATIBLE_HOST = "(x86_64|aarch64).*-linux"
inherit native
INHIBIT_SYSROOT_STRIP = "1"
do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
	install -d ${D}${libdir}/zig ${D}${bindir}
	cp -r --no-preserve=ownership ${S}/. ${D}${libdir}/zig/
	ln -s ../lib/zig/zig ${D}${bindir}/zig
}
