SUMMARY = "BATTERY HAL"
HOMEPAGE = "https://github.com/rdkcentral/rdkb-halif-battery"

LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=86d3f3a95c324c9479bd8986968f4327"

SRC_URI = "git://git@github.com/rdk-gdcs/rdkb-halif-battery.git;branch=develop;protocol=ssh;name=rdkb-halif-battery"
SRCREV = "65a4be5889903b03c091e559f748798e6f140238"

S = "${WORKDIR}/git"

CFLAGS_append = " -I=${includedir}/ccsp "

do_install () {
   install -d ${D}/usr/include/
   install -m 0644 ${S}/Battery.h ${D}/usr/include
}

FILES_${PN} = " \
/usr/include/ \
"
