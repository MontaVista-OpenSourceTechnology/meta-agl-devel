SUMMARY = "Dynamic linker search path for Yoriito client libraries"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

do_install() {
    install -d ${D}${sysconfdir}/ld.so.conf.d
    echo "${libdir}/yoriito" > ${D}${sysconfdir}/ld.so.conf.d/yoriito.conf
}
