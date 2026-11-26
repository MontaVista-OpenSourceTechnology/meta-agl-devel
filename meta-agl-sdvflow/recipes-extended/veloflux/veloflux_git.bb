SUMMARY = "Stream processing engine for vehicle data"
HOMEPAGE = "https://gerrit.automotivelinux.org/gerrit/admin/repos/staging/VeloFlux"
LICENSE = "MPL-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=f75d2927d3c1ed2414ef72048f5ad640"

SRC_URI = "git://gerrit.automotivelinux.org/gerrit/staging/VeloFlux;protocol=https;branch=master \
           file://veloflux.service"
SRCREV = "c737a1e7a5d355913584e54ac0b520c70bf0c16a"
PV = "0.0.1+git"

inherit cargo cargo-update-recipe-crates pkgconfig systemd
require veloflux-crates.inc

DEPENDS += "openssl protobuf-native sqlite3 zlib zstd"
CARGO_BUILD_FLAGS:append = " --bin veloflux --no-default-features --features allocator-system,metrics,wasm_udf"

oe_cargo_fix_env:append() {
    # protobuf-src infers a GNU host tuple from the compiler's basename.
    # Use the build compilers directly for native crates.
    export HOST_CC="${BUILD_CC}"
    export HOST_CXX="${BUILD_CXX}"
    unset CONFIG_SITE
}

SYSTEMD_SERVICE:${PN} = "veloflux.service"

do_install:append() {
    install -Dm0644 ${UNPACKDIR}/veloflux.service ${D}${systemd_system_unitdir}/veloflux.service
}
