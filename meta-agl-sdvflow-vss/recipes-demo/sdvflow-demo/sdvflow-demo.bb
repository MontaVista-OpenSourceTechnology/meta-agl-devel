SUMMARY = "Configure the BusMirror to Yoriito VISS demo"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://kura_mapping.json \
           file://veloflux-demo-init.sh \
           file://veloflux-demo-init.service"
S = "${UNPACKDIR}"

inherit allarch systemd

RDEPENDS:${PN} = "asc2busmirror curl jq kura veloflux veloflux-busmirror-schema velort yoriito-vss"
SYSTEMD_SERVICE:${PN} = "veloflux-demo-init.service"

do_install() {
    install -Dm0644 ${S}/kura_mapping.json ${D}${sysconfdir}/veloflux/kura_mapping.json
    install -Dm0755 ${S}/veloflux-demo-init.sh ${D}${bindir}/veloflux-demo-init.sh
    install -Dm0644 ${S}/veloflux-demo-init.service ${D}${systemd_system_unitdir}/veloflux-demo-init.service
}
