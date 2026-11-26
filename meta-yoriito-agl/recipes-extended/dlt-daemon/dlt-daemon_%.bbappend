inherit update-alternatives

ALTERNATIVE:${PN} += "dltconf"
ALTERNATIVE_LINK_NAME[dltconf] = "${sysconfdir}/dlt.conf"
ALTERNATIVE_TARGET[dltconf] = "${sysconfdir}/dlt.conf.dlt-daemon"
ALTERNATIVE_PRIORITY[dltconf] = "50"

do_install:append() {
    mv ${D}${sysconfdir}/dlt.conf ${D}${sysconfdir}/dlt.conf.dlt-daemon
}
