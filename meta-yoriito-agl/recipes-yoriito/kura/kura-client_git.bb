SUMMARY = "Yoriito VISS client libraries and protobuf definitions"
require kura.inc

inherit cmake

DEPENDS += "protobuf protobuf-native grpc grpc-native yoriito-common-library"
OECMAKE_SOURCEPATH = "${S}/client/cc"
CXXFLAGS:append = " -I${STAGING_INCDIR}/yoriito"
LDFLAGS:append = " -L${STAGING_LIBDIR}/yoriito"

do_install:append() {
    install -d ${D}${datadir}/yoriito/proto
    cp -R --no-preserve=ownership ${S}/external/yoriito-viss/proto/. ${D}${datadir}/yoriito/proto/
}

FILES:${PN} += "${libdir}/yoriito ${datadir}/yoriito/proto"
RDEPENDS:${PN} += "ldconfig-yoriito"
