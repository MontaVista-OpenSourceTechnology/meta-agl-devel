SUMMARY = "Generate and replay CAN ASC traces as BusMirror MQTT messages"
HOMEPAGE = "https://git.automotivelinux.org/staging/VeloFlux/"
LICENSE = "MPL-2.0 & MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=f75d2927d3c1ed2414ef72048f5ad640 \
                    file://tools/asc2busmirror/LICENSE.MIT;md5=73bc46af717c32754520abfb009055e5"

# The replay tool is also independently buildable from its Gerrit patch set.
SRC_URI = "git://gerrit.automotivelinux.org/gerrit/staging/VeloFlux;protocol=https;nobranch=1 \
           file://asc2busmirror.service \
           file://vehicle-demo.asc"
SRCREV = "913a4b41e07b714d64331bcbf6e67449277561a8"
PV = "0.1.0+git"

inherit cargo cargo-update-recipe-crates systemd
require asc2busmirror-crates.inc

CARGO_SRC_DIR = "tools/asc2busmirror"
CARGO_LOCK_SRC_DIR = "${S}/${CARGO_SRC_DIR}"
SYSTEMD_SERVICE:${PN} = "asc2busmirror.service"
RDEPENDS:${PN} += "velort"

do_install:append() {
    install -d ${D}${sysconfdir}/asc2busmirror
    install -m0644 ${S}/${CARGO_SRC_DIR}/configs/*.yaml ${D}${sysconfdir}/asc2busmirror/
    install -m0644 ${UNPACKDIR}/vehicle-demo.asc ${D}${sysconfdir}/asc2busmirror/
    sed -i 's|/tmp/vehicle-demo.asc|${sysconfdir}/asc2busmirror/vehicle-demo.asc|' \
        ${D}${sysconfdir}/asc2busmirror/vehicle-replay-live.yaml
    install -Dm0644 ${UNPACKDIR}/asc2busmirror.service ${D}${systemd_system_unitdir}/asc2busmirror.service
}
