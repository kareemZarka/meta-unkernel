SUMMARY = "A web page that boots this build's image on unkernel, in the browser"
DESCRIPTION = "unkernel's browser SDK and kernel (unkernel.wasm, from its npm \
package) with xterm.js and a page that boots the image next to it. The page \
is deployed to ${DEPLOY_DIR_IMAGE}/unkernel-web; serve that directory and the \
image with HTTP Range support (GitHub Pages does)."
HOMEPAGE = "https://unkernel.dev"
LICENSE = "MIT & GPL-2.0-only"
LIC_FILES_CHKSUM = "\
    file://${UNPACKDIR}/unkernel/package/LICENSE;md5=59530bdf33659b29e73d4adb9f9f6552 \
    file://${UNPACKDIR}/unkernel/package/LICENSE-MIT;md5=7e49bcf097ab4ab35219c6cc3bbcac7a \
    file://${UNPACKDIR}/xterm/package/LICENSE;md5=a6f7d231a2745fd8aaa465e2dd7c7c04 \
"

# npm versions carry a build stamp after the release.
UNKERNEL_VERSION = "${PV}-261202-b033dc7"
XTERM_VERSION = "5.5.0"
XTERM_FIT_VERSION = "0.10.0"
SRC_URI = "\
    https://registry.npmjs.org/unkernel/-/unkernel-${UNKERNEL_VERSION}.tgz;subdir=unkernel;name=unkernel \
    https://registry.npmjs.org/@xterm/xterm/-/xterm-${XTERM_VERSION}.tgz;subdir=xterm;name=xterm \
    https://registry.npmjs.org/@xterm/addon-fit/-/addon-fit-${XTERM_FIT_VERSION}.tgz;subdir=xterm-fit;name=fit \
    file://index.html \
"
SRC_URI[unkernel.sha256sum] = "8d080d9446794c444e5a86704781d23e7ce33638c795d2293338a728977a91c3"
SRC_URI[xterm.sha256sum] = "bd954fa721872170188cc5d7e83e88db3c83c9a18a4e8d24c2783d26491f59d2"
SRC_URI[fit.sha256sum] = "917ac44972453d5eed52edc1e50260c76398ce48cf2290c2e60671102bba0b33"

S = "${UNPACKDIR}"

inherit allarch deploy nopackages

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_deploy() {
	d=${DEPLOYDIR}/unkernel-web
	install -d $d/unkernel $d/xterm
	cp -r ${S}/unkernel/package/dist/. $d/unkernel/
	install -m 0644 ${S}/xterm/package/lib/xterm.js ${S}/xterm/package/css/xterm.css \
		${S}/xterm-fit/package/lib/addon-fit.js $d/xterm/
	install -m 0644 ${S}/index.html $d/
}
addtask deploy after do_unpack before do_build
