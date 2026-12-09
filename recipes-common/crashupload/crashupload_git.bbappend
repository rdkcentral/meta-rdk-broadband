do_install_append() {

        install -d ${D}${systemd_unitdir}/system
        install -m 0644 ${WORKDIR}/git/coredump-upload.service ${D}${systemd_unitdir}/system/
        install -m 0644 ${WORKDIR}/git/coredump-upload.path ${D}${systemd_unitdir}/system/
        install -m 0644 ${WORKDIR}/git/minidump-on-bootup-upload.service ${D}${systemd_unitdir}/system/
        install -m 0644 ${WORKDIR}/git/minidump-on-bootup-upload.timer ${D}${systemd_unitdir}/system/
        sed -i -e "\$aType=oneshot\n\n[Install]\nWantedBy=multi-user.target\n" ${D}${systemd_unitdir}/system/coredump-upload.service
        sed -i -e '/Path Exists.*/aAfter=network-online.target\nRequires=network-online.target' ${D}${systemd_unitdir}/system/coredump-upload.path
        sed -i -e '/PathChanged=.*/aUnit=coredump-upload.service'  ${D}${systemd_unitdir}/system/coredump-upload.path
        sed -i -- 's/WantedBy=.*/WantedBy=wan-initialized.target/g' ${D}${systemd_unitdir}/system/coredump-upload.path
        sed -i -- 's/WantedBy=.*/WantedBy=wan-initialized.target/g' ${D}${systemd_unitdir}/system/coredump-upload.service
}

do_configure_prepend() {
        sed -i -e 's/ -lrfcapi//g' ${WORKDIR}/git/c_sourcecode/src/Makefile.am
}

SYSTEMD_SERVICE_${PN}_append = " coredump-upload.service \
                                 coredump-upload.path \
                                 minidump-on-bootup-upload.service \
                                 minidump-on-bootup-upload.timer \
"

IS_EXTENDER = "false"
IS_EXTENDER_extender = "true"

DEPENDS_append = "${@bb.utils.contains('IS_EXTENDER', 'true', '', ' utopia', d)}"
EXTRA_OEMAKE_append = "${@bb.utils.contains('IS_EXTENDER', 'true', '', ' LIBS=-lsyscfg\\ -lsysevent', d)}"
CFLAGS_append = "${@bb.utils.contains('IS_EXTENDER', 'true', '', ' -DBROADBAND', d)}"
