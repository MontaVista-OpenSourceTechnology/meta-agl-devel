SUMMARY = "MQTT broker and client for software-defined vehicles"
HOMEPAGE = "https://gerrit.automotivelinux.org/gerrit/admin/repos/staging/VeloRT"
LICENSE = "MPL-2.0 & MIT & Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=f75d2927d3c1ed2414ef72048f5ad640 \
                    file://nng/extern/msquic/LICENSE;md5=ee51f94efd0db5b258b5b1b8107fea02 \
                    file://nng/extern/msquic/submodules/quictls/LICENSE.txt;md5=c75985e733726beaba57bc5253e96d04"

# Only MsQuic and its QuicTLS backend are needed from the submodule trees.
SRC_URI = "git://gerrit.automotivelinux.org/gerrit/staging/VeloRT;protocol=https;nobranch=1;name=velort \
           git://github.com/microsoft/msquic.git;protocol=https;nobranch=1;name=msquic;destsuffix=${BP}/nng/extern/msquic \
           git://github.com/quictls/openssl.git;protocol=https;nobranch=1;name=quictls;destsuffix=${BP}/nng/extern/msquic/submodules/quictls \
           file://0001-msquic-cross-compile-quictls.patch \
           file://velort.service"
SRCREV_velort = "f62e2d9fbaea034c10a510479628071524ac577c"
SRCREV_msquic = "87b53085d76bd7920d490a6f226c9999b6614d14"
SRCREV_quictls = "ff36838bb69801cad56823159a036977bcbe5c75"
SRCREV_FORMAT = "velort_msquic_quictls"
PV = "1.5.8+git"

inherit cmake pkgconfig siteinfo systemd

DEPENDS += "apache-arrow c-ares mbedtls openssl perl-native zlib"

QUIC_OPENSSL_TARGET = "linux-generic${SITEINFO_BITS}"
QUIC_OPENSSL_TARGET:x86-64 = "linux-x86_64"
QUIC_OPENSSL_TARGET:aarch64 = "linux-aarch64"
QUIC_OPENSSL_TARGET:arm = "linux-armv4"

EXTRA_OECMAKE += " \
    -DVELORT_RUNTIME=ON \
    -DBUILD_CLIENT=ON \
    -DENABLE_DASHBOARD=OFF \
    -DENABLE_PARQUET=ON \
    -DENABLE_PARQUET_SHARED=ON \
    -DNNG_ENABLE_TLS=ON \
    -DNNG_ENABLE_QUIC=ON \
    -DINTERNAL_MSQUIC_INCLUDE_DIR=${S}/nng/extern/msquic/src/inc \
    -DMSQUIC_INCLUDE_DIR=${S}/nng/extern/msquic/src/inc \
    -DQUIC_OPENSSL_TARGET=${QUIC_OPENSSL_TARGET} \
    -DQUIC_OPENSSLDIR=${sysconfdir}/ssl \
    -DQUIC_BUILD_TEST=OFF \
    -DQUIC_BUILD_TOOLS=OFF \
"
EXTRA_OECMAKE:append:aarch64 = " -DCMAKE_TARGET_ARCHITECTURE=arm64"

SYSTEMD_SERVICE:${PN} = "velort.service"
CONFFILES:${PN} += "${sysconfdir}/velort/velort.conf"

do_install:append() {
    install -Dm0644 ${UNPACKDIR}/velort.service ${D}${systemd_system_unitdir}/velort.service

    # The bundled MsQuic exports reference its private QuicTLS build tree.
    rm -rf ${D}${datadir}/msquic
    rmdir --ignore-fail-on-non-empty ${D}${datadir}
}
