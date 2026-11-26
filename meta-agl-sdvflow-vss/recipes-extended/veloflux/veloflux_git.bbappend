# Build the demo schema from the same checkout as the stream processor.
python do_busmirror_schema() {
    from pathlib import Path
    import zipfile

    source = Path(d.getVar("S")) / "distros/sdv/tests/data/busmirror"
    archive = Path(d.getVar("WORKDIR")) / "busmirror-schema/vehicle-busmirror.zip"
    with zipfile.ZipFile(archive, "w") as output:
        for name in ("vehicle.json", "vehicle/chassis.dbc", "vehicle/propulsion.dbc"):
            # ZipInfo fixes the timestamp at the ZIP epoch regardless of checkout time.
            entry = zipfile.ZipInfo(name)
            entry.external_attr = 0o100644 << 16
            output.writestr(entry, (source / name).read_bytes())
}
do_busmirror_schema[cleandirs] = "${WORKDIR}/busmirror-schema"
addtask busmirror_schema after do_unpack before do_install

do_install:append() {
    install -Dm0644 ${WORKDIR}/busmirror-schema/vehicle-busmirror.zip \
        ${D}${sysconfdir}/veloflux/vehicle-busmirror.zip
}

PACKAGES =+ "${PN}-busmirror-schema"
FILES:${PN}-busmirror-schema = "${sysconfdir}/veloflux/vehicle-busmirror.zip"
