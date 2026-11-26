SUMMARY = "Yoriito Kura VISS server"
require kura.inc

inherit cargo cargo-update-recipe-crates systemd
require kura-crates.inc

SRC_URI += "file://kura.service"
DEPENDS += "protobuf-native"
CARGO_SRC_DIR = "kura"
CARGO_LOCK_SRC_DIR = "${S}/kura"
SYSTEMD_SERVICE:${PN} = "kura.service"
RDEPENDS:${PN} += "yoriito-vss"

do_install:append() {
    install -Dm0644 ${S}/kura/config.yml ${D}${sysconfdir}/yoriito/viss/config.yml
    install -m0644 ${S}/kura/assets/server.json ${D}${sysconfdir}/yoriito/viss/
    sed -i -e 's|\(vss_path:\).*|\1 vss.json|' \
           -e 's|\(server_path:\).*|\1 server.json|' \
           ${D}${sysconfdir}/yoriito/viss/config.yml
    install -Dm0644 ${UNPACKDIR}/kura.service ${D}${systemd_system_unitdir}/kura.service
}
