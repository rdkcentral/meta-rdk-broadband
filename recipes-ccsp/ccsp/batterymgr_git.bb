SUMMARY = "Battery Manager"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=175792518e4ac015ab6696d16c4f607e"

require recipes-ccsp/ccsp/ccsp_common.inc
DEPENDS = "ccsp-common-library rbus rdk-logger breakpad breakpad-wrapper telemetry utopia batteryhal"
RDEPENDS_${PN} += " batteryhal"

SRC_URI = "git://github.com/rdkcentral/battery-manager.git;branch=develop"
SRCREV = "02f5f950aab56b20cbe3463f887e458c54e149d6"
S = "${WORKDIR}/git"

CFLAGS_append = " -I${STAGING_INCDIR} "
EXTRA_OECMAKE += " -DCMAKE_CXX_FLAGS='${CXXFLAGS} -I${STAGING_INCDIR}' -DCMAKE_SYSROOT='${STAGING_DIR_TARGET}'"



EXTRA_OECMAKE_BUILD = ""

inherit cmake externalsrc breakpad-wrapper

do_install () {
    install -d ${D}${bindir}
    install -d ${D}${libdir}
    install -d ${D}${systemd_unitdir}/system ${D}${sysconfdir}

    install -m 0644 ${S}/systemd_units/batterymanager.service ${D}${systemd_unitdir}/system/batterymanager.service
    install -m 0755 ${B}/batteryManager ${D}${bindir}/batteryManager
    install -m 0755 ${B}/batteryManager ${D}${bindir}/batteryManager
}

FILES_${PN} = " ${bindir}/* ${libdir}/* "


PATH_prepend = "${STAGING_BINDIR_NATIVE}/:"

inherit systemd syslog-ng-config-gen logrotate

SYSLOG-NG_FILTER = "batteryManager"
SYSLOG-NG_SERVICE_batterymanager = "batterymanager.service"
SYSLOG-NG_DESTINATION_batterymanager = "BatteryManager.txt"
SYSLOG-NG_LOGRATE_batterymanager = "very-high"

LOGROTATE_NAME    = "batterymanager"
LOGROTATE_LOGNAME_batterymanager = "BatteryManager.txt"
LOGROTATE_SIZE_MEM_batterymanager    = "250000"
LOGROTATE_ROTATION_MEM_batterymanager  = "2"
LOGROTATE_SIZE_batterymanager    = "512000"
LOGROTATE_ROTATION_batterymanager  = "5"

SYSTEMD_SERVICE_${PN} = "batterymanager.service"
SYSTEMD_AUTO_ENABLE = "${@bb.utils.contains('DISTRO_FEATURES', 'xle_ble', 'disable', 'enable', d)}"
