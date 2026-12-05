SUMMARY = "Glue for booting a Yocto image under unkernel"
DESCRIPTION = "inittab entries that run unkernel's kw layer (rc, welcome, net) and \
kwbox on the console, the kw-distro name, and a 'user' account with sudo. \
kwbox and /usr/lib/kw come from unkernel's base layer at boot and must not be in the image."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://inittab-kw file://kw-sudoers"
S = "${UNPACKDIR}"

inherit allarch

do_install() {
	install -Dm0644 ${S}/inittab-kw ${D}${datadir}/kw-distro/inittab-kw
	# 0750, as sudo-lib has it: rpm refuses a directory two packages own with different modes.
	install -d -m 0750 ${D}${sysconfdir}/sudoers.d
	install -m 0440 ${S}/kw-sudoers ${D}${sysconfdir}/sudoers.d/kw-user
	install -d ${D}${libdir}
	echo yocto > ${D}${libdir}/kw-distro
}

# Append the kw entries to sysvinit's inittab in the image (the file belongs to
# sysvinit-inittab, so do it at rootfs time rather than in a second package).
pkg_postinst:${PN}() {
	grep -q kwbox $D${sysconfdir}/inittab || cat $D${datadir}/kw-distro/inittab-kw >> $D${sysconfdir}/inittab
}

FILES:${PN} = "${datadir}/kw-distro ${sysconfdir}/sudoers.d/kw-user ${libdir}/kw-distro"
RDEPENDS:${PN} = "os-release sudo sysvinit-inittab"
