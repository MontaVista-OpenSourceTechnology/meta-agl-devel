SUMMARY = "Common library for the Yoriito vehicle API"
HOMEPAGE = "https://github.com/yoriito/vehicle-api"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=e23fadd6ceef8c618fc1c65191d846fa"

SRC_URI = "git://github.com/yoriito/vehicle-api.git;protocol=https;branch=main \
           file://0001-include-cstdint-in-timebased-filter.patch"
SRCREV = "00a8062b3a0bc3ff4f2ab2f797e3db6c37063efb"

inherit cmake update-alternatives

DEPENDS += "dlt-daemon protobuf protobuf-native grpc-native"
EXTRA_OECMAKE += "-DBUILD_COMMON=ON -DBUILD_SIGNAL=OFF"
CXXFLAGS:append = " -I${STAGING_INCDIR}/yoriito"
LDFLAGS:append = " -L${STAGING_LIBDIR}/yoriito"

ALTERNATIVE:${PN} += "dltconf"
ALTERNATIVE_LINK_NAME[dltconf] = "${sysconfdir}/dlt.conf"
ALTERNATIVE_TARGET[dltconf] = "${sysconfdir}/dlt.conf.yoriito"
ALTERNATIVE_PRIORITY[dltconf] = "100"

do_install:append() {
    mv ${D}${sysconfdir}/dlt.conf ${D}${sysconfdir}/dlt.conf.yoriito
}

FILES:${PN} += "${libdir}/yoriito"
RDEPENDS:${PN} += "ldconfig-yoriito"
