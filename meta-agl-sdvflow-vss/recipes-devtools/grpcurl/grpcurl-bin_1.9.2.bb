SUMMARY = "Command-line client for gRPC"
HOMEPAGE = "https://github.com/fullstorydev/grpcurl"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=e9756d955ef4024fe1e04ce06790522a"

COMPATIBLE_HOST = "(x86_64|aarch64).*-linux"
GRPCURL_ARCH:x86-64 = "x86_64"
GRPCURL_ARCH:aarch64 = "arm64"
SRC_URI = "https://github.com/fullstorydev/grpcurl/releases/download/v${PV}/grpcurl_${PV}_linux_${GRPCURL_ARCH}.tar.gz;subdir=${BP};name=${GRPCURL_ARCH}"
SRC_URI[x86_64.sha256sum] = "1c7caf2628d8607d8a3bbee5ce7786bba4879abe566b075a4f129a97ccfa8465"
SRC_URI[arm64.sha256sum] = "ebff3d0d022ad1c2010a1749048a6dccd7a41edf87093e80c7f649fcbb8eb751"

do_install() {
    install -Dm0755 ${S}/grpcurl ${D}${bindir}/grpcurl
}

INSANE_SKIP:${PN} += "already-stripped"
