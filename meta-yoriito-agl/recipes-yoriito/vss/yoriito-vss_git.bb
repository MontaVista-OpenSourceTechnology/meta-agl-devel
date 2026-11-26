SUMMARY = "Yoriito VSS model based on COVESA VSS 5.0"
HOMEPAGE = "https://github.com/yoriito/yoriito-vss"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=e23fadd6ceef8c618fc1c65191d846fa"

SRC_URI = "git://github.com/yoriito/yoriito-vss.git;protocol=https;branch=main"
SRCREV = "3d3ea440ac50499c208df2b5d2596cdb96d9be66"

inherit allarch

do_install() {
    install -Dm0644 ${S}/artifact/yoriito_vss_v5.0.json ${D}${sysconfdir}/yoriito/viss/vss.json
    install -Dm0644 ${S}/artifact/yoriito_vss_v5.0.csv ${D}${datadir}/yoriito/yoriito_vss_v5.0.csv
}

FILES:${PN} += "${datadir}/yoriito"
