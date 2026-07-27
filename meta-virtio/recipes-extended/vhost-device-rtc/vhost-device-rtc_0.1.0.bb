SUMMARY = "vhost RTC backend device"
DESCRIPTION = "A vhost-user backend that emulates a VirtIO rtc device"
HOMEPAGE = "https://github.com/rust-vmm/vhost-device"


LICENSE = "Apache-2.0 | BSD-3-Clause"

LIC_FILES_CHKSUM = "\
    file://LICENSE-APACHE;md5=3b83ef96387f14655fc854ddc3c6bd57 \
    file://LICENSE-BSD-3-Clause;md5=2489db1359f496fff34bd393df63947e \
"

SRC_URI = "\
    git://github.com/rust-vmm/vhost-device.git;name=vhost-device;protocol=https;branch=main \
    file://vhost-device-rtc.service \
"
SRCREV = "e453614ae2d331669997368044a489ac1e4c429c"

CARGO_VENDORING = "1"
require ${BPN}-crates.inc

inherit cargo cargo-update-recipe-crates
inherit pkgconfig

CARGO_SRC_DIR = "vhost-device-rtc"
CARGO_LOCK_PATH = "${S}/Cargo.lock"

inherit systemd

do_install:append() {
    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${UNPACKDIR}/vhost-device-rtc.service ${D}${systemd_unitdir}/system/
}

FILES:${PN} += " ${systemd_unitdir}/system/vhost-device-rtc.service "
SYSTEMD_SERVICE:${PN} = "vhost-device-rtc.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"
