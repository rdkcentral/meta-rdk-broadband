SUMMARY = "RDK OpenTelemetry Collector - Lightweight C-based OTLP collector"
DESCRIPTION = "A lightweight C-based OpenTelemetry collector designed for RDK platforms \
to receive, process, and export distributed traces via OTLP/HTTP protocol."
SECTION = "utils"
INSANE_SKIP += "license"
LICENSE = "CLOSED"

# Version
PV = "0.1.2"
PR = "r0"

# Source location - opentelemetry-collector folder from meta layer
SRC_URI = " \
        git://github.com/rdk-common/rdk-distributed-tracer;protocol=ssh;destsuffix=rdk-distributed-tracer;name=rdkcol \
"

SRCREV_FORMAT = "rdkcol"
SRCREV_rdkcol = "4609b70fb8d4703559b5f697b861630bd79cb845"

inherit comcast-package-deploy

RDKCOL_DIR = "${WORKDIR}/rdk-distributed-tracer/rdk-otel-collector"
S = "${RDKCOL_DIR}/opentelemetry-collector"

# Dependencies
DEPENDS = "curl libmicrohttpd json-c libyaml opentelemetry-cpp rdkcertconfig openssl"
# Transitive link deps pulled in by RdkCertSelector / librdkconfig:
#   safec         -> _memset_s_chk
#   libsyswrapper -> v_secure_popen / v_secure_pclose (secure_wrapper)
#   rdk-logger    -> rdk_logger_msg_printf (rdkloggers)
DEPENDS += "safec libsyswrapper rdk-logger utopia"
RDEPENDS_${PN} = "curl libmicrohttpd json-c libyaml opentelemetry-cpp rdkcertconfig"
# CA trust store required at runtime for server certificate verification (TLS/mTLS).
RDEPENDS_${PN} += "ca-certificates"

# Use CMake build system
inherit cmake pkgconfig

# CMake configuration
EXTRA_OECMAKE = " \
    -DCMAKE_BUILD_TYPE=Release \
    -DCMAKE_INSTALL_PREFIX=${prefix} \
    -DENABLE_OTEL_SDK_BRIDGE=ON \
"

EXTRA_OECMAKE_append = " -DRDKB_BUILD=ON"

# Compiler flags
CFLAGS_append = " -Wall -Wextra -pthread"

do_install() {
    # Create installation directories
    install -d ${D}${bindir}
    install -d ${D}${sysconfdir}/rdk-otel-collector

    # Debug: List build directory contents
    bbnote "Build directory contents:"
    ls -la ${B} || true

    # Check multiple possible locations for the binary
    install -m 0755 ${B}/otel-collector ${D}${bindir}/rdk-otel-collector

    # Install configuration files
    install -m 0644 ${RDKCOL_DIR}/opentelemetry-collector/config/c-collector-jaeger.yaml  ${D}${sysconfdir}/rdk-otel-collector/collector-config.yaml
    install -m 0644 ${RDKCOL_DIR}/opentelemetry-collector/config/collector-config-sandbox-rdkb.yaml  ${D}${sysconfdir}/rdk-otel-collector/collector-config-sandbox.yaml

    # Install systemd service file (if using systemd)
    if ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'true', 'false', d)}; then
        install -d ${D}${systemd_system_unitdir}
        install -m 0644 ${RDKCOL_DIR}/rdk-otel-collector-rdkb.service ${D}${systemd_system_unitdir}/rdk-otel-collector.service
    fi

    install -d ${D}/opt/secure
}

# Package files
FILES_${PN} = " \
    ${bindir}/rdk-otel-collector \
    ${sysconfdir}/rdk-otel-collector/collector-config.yaml \
    ${sysconfdir}/rdk-otel-collector/collector-config-sandbox.yaml \
    ${systemd_system_unitdir}/rdk-otel-collector.service \
    /opt/secure \
"

FILES_${PN}-dev = ""
FILES_${PN}-staticdev = ""

# Systemd integration
inherit ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'systemd', '', d)}
SYSTEMD_SERVICE_${PN} = "rdk-otel-collector.service"
SYSTEMD_AUTO_ENABLE = "enable"
