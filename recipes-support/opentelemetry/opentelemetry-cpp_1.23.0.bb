SUMMARY = "Open Telemetry Library"
DESCRIPTION = "An Observability framework to create and manage telemetry data \
such as traces, metrics, and logs."
HOMEPAGE = "https://github.com/open-telemetry/opentelemetry-cpp"
SECTION = "libs"
INSANE_SKIP += "license"
LICENSE = "CLOSED"

# Allow overriding opentelemetry-cpp branch/tag (equivalent to -b $OTEL_VERSION)
OTEL_VERSION ?= "main"

# Build-time and native tool dependencies (protoc must be available)
DEPENDS = "nlohmann-json curl protobuf protobuf-native utopia"

# Fetch opentelemetry-cpp with submodules (equivalent to --recurse-submodules)
SRC_URI = "git://github.com/open-telemetry/opentelemetry-cpp.git;protocol=https;branch=${OTEL_VERSION};submodules=1;name=otel-sdk \
           git://github.com/rdk-common/rdk-distributed-tracer;protocol=ssh;destsuffix=rdk-distributed-tracer;name=instrumentation \
          "
# Pin to the commit you already used for reproducibility:
SRCREV_otel-sdk = "ea1f0d61ce5baa5584b097266bf133d1f31e3607"
SRCREV_instrumentation = "4609b70fb8d4703559b5f697b861630bd79cb845"

SRCREV_FORMAT = "otel-sdk_instrumentation"

BASEVERSION = "1.23.0"
PV = "0.1.2"

S = "${WORKDIR}/git"

# Fetch the opentelemetry-proto repository (use git fetch). We place it under ${WORKDIR}/opentelemetry-proto
# This avoids relying on an archive tag that may not exist.
SRC_URI += " \
    https://github.com/open-telemetry/opentelemetry-proto/archive/refs/tags/v1.7.0.tar.gz;subdir=opentelemetry-proto;downloadfilename=opentelemetry-proto-v1.7.0.tar.gz \
"
SRC_URI[sha256sum] = "11330d850f5e24d34c4246bc8cb21fcd311e7565d219195713455a576bb11bed"

SRCREV_FORMAT = "multiple"

inherit cmake pkgconfig lib_package

LDFLAGS_append_riscv32 = " -latomic"

# Set default build type
BUILD_TYPE ?= "Release"
INSTALL_PREFIX ?="/usr"

# CMake flags and options
EXTRA_OECMAKE_append = " \
    -DOTELCPP_VERSIONED_LIBS=ON \
    -DBUILD_SHARED_LIBS=ON \
    -DCMAKE_BUILD_TYPE=${BUILD_TYPE} \
    -DCMAKE_INSTALL_PREFIX=${INSTALL_PREFIX} \
    -DWITH_HTTP=ON \
    -DWITH_OTLP_HTTP=ON \
    -DWITH_METRICS_PREVIEW=ON \
    -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
    -DWITH_JAEGER=ON \
    -DWITH_ZIPKIN=ON \
    -DWITH_PROMETHEUS=OFF \
    -DBUILD_TESTING=OFF \
    -DWITH_EXAMPLES=OFF \
    -DWITH_LOGS_PREVIEW=ON \
    -DWITH_ABSEIL=OFF \
    -DOPENTELEMETRY_INSTALL=ON \
    -DWITH_STL=OFF \
    -DCMAKE_CXX_STANDARD=17 \
"

# Ensure protoc from protobuf-native is used by CMake and prevent FetchContent network fetches
EXTRA_OECMAKE_append = " -DProtobuf_PROTOC_EXECUTABLE=${STAGING_BINDIR_NATIVE}/protoc -DFETCHCONTENT_FULLY_DISCONNECTED=ON "

# Relax some strict warnings that may break cross-compile builds
CXXFLAGS_append = " -Wno-error=deprecated-declarations -Wno-error"

FILES_${PN} += " /usr/lib/libopentelemetry*.so.* "

# Robust copying of opentelemetry-proto checkout into CMake FetchContent expected location
do_configure_prepend () {
    # BitBake git fetcher with destsuffix=opentelemetry-proto should place the checkout here
    candidate1="${WORKDIR}/opentelemetry-proto"
    # fallback: sometimes fetcher names differ; look for opentelemetry-proto* directories
    candidate2="$(ls -d ${WORKDIR}/opentelemetry-proto* 2>/dev/null | head -n1 || true)"
    proto_dst="${B}/_deps/opentelemetry-proto-src"

    if [ -d "${candidate1}" ] ; then
        proto_src="${candidate1}"
    elif [ -n "${candidate2}" ] && [ -d "${candidate2}" ] ; then
        proto_src="${candidate2}"
    else
        bbwarn "opentelemetry-proto sources not found under ${WORKDIR}; listing ${WORKDIR}:"
        ls -la "${WORKDIR}" || true
        bbwarn "Ensure SRC_URI includes a fetchable opentelemetry-proto repository (we expect ${WORKDIR}/opentelemetry-proto)."
        false
    fi

    bbnote "Preparing opentelemetry-proto sources for offline configure: src=${proto_src} dst=${proto_dst}"

    rm -rf "${proto_dst}"
    mkdir -p "${proto_dst}"

    # Copy such that ${proto_dst}/opentelemetry/proto/common/v1/common.proto exists
    if [ -f "${proto_src}/opentelemetry/proto/common/v1/common.proto" ] ; then
        cp -a "${proto_src}/." "${proto_dst}/"
    else
        found=""
        for d in "${proto_src}"/* ; do
            if [ -d "${d}/opentelemetry/proto" ] ; then
                cp -a "$d/." "${proto_dst}/"
                found=1
                break
            fi
        done
        if [ -z "${found}" ] ; then
            # Last resort: copy everything
            cp -a "${proto_src}/." "${proto_dst}/"
        fi
    fi

    if [ ! -f "${proto_dst}/opentelemetry/proto/common/v1/common.proto" ] ; then
        bbwarn "After copy, expected proto file ${proto_dst}/opentelemetry/proto/common/v1/common.proto does NOT exist."
        find "${proto_dst}" -maxdepth 6 -type f | sed -n '1,80p' || true
        false
    else
        bbnote "Proto files prepared: ${proto_dst}/opentelemetry/proto/common/v1/common.proto exists."
    fi
}

INSTRUMENTATION_DIR = "${WORKDIR}/rdk-distributed-tracer/instrumentation"
# Build RDK instrumentation library after OpenTelemetry
do_compile_append() {
    cd ${WORKDIR}

    # Copy instrumentation files to build directory
    cp ${INSTRUMENTATION_DIR}/rdk_otel_instrumentation.cpp ${B}/
    cp ${INSTRUMENTATION_DIR}/rdk_otlp_instrumentation.h ${B}/

    # Build the instrumentation library
    ${CXX} ${CXXFLAGS} ${LDFLAGS} -DRDKB_BUILD -shared -fPIC -std=c++17 \
        -Wl,-soname,librdk_otlp.so.1 \
        -I${B} \
        -I${S}/api/include \
        -I${S}/sdk/include \
        -I${S}/ext/include \
        -I${S}/exporters/otlp/include \
        -I${B}/generated/third_party/opentelemetry-proto \
        ${INSTRUMENTATION_DIR}/rdk_otel_instrumentation.cpp \
        -L${B}/sdk/src/trace \
        -L${B}/sdk/src/metrics \
        -L${B}/sdk/src/logs \
        -L${B}/sdk/src/resource \
        -L${B}/sdk/src/common \
        -L${B}/exporters/otlp \
        -L${B}/ext/src/http/client/curl \
        -lopentelemetry_exporter_otlp_http \
        -lopentelemetry_exporter_otlp_http_client \
        -lopentelemetry_exporter_otlp_http_metric \
        -lopentelemetry_exporter_otlp_http_log \
        -lopentelemetry_otlp_recordable \
        -lopentelemetry_trace \
        -lopentelemetry_metrics \
        -lopentelemetry_logs \
        -lopentelemetry_resources \
        -lopentelemetry_common \
        -lopentelemetry_http_client_curl \
        -lprotobuf \
        -lcurl \
        -lpthread \
        -o ${B}/librdk_otlp.so.1.0.0

    # Create symlinks
    cd ${B}
    ln -sf librdk_otlp.so.1.0.0 librdk_otlp.so.1
    ln -sf librdk_otlp.so.1 librdk_otlp.so

    bbnote "RDK OTLP instrumentation library built successfully"
}

# Install RDK instrumentation library along with OpenTelemetry
do_install_append() {
    # Install RDK instrumentation library
    install -d ${D}${libdir}
    install -m 0755 ${B}/librdk_otlp.so.1.0.0 ${D}${libdir}/
    ln -sf librdk_otlp.so.1.0.0 ${D}${libdir}/librdk_otlp.so.1
    ln -sf librdk_otlp.so.1 ${D}${libdir}/librdk_otlp.so

    # Install RDK instrumentation header
    install -d ${D}${includedir}
    install -m 0644 ${INSTRUMENTATION_DIR}/rdk_otlp_instrumentation.h ${D}${includedir}/

    bbnote "RDK OTLP instrumentation library installed to ${D}${libdir}"
}

# Package files - CRITICAL: Include ALL versions in runtime package
FILES_${PN} += "${libdir}/libopentelemetry*.so.* \
                ${libdir}/librdk_otlp.so.1.0.0 \
                ${libdir}/librdk_otlp.so.1 \
                ${libdir}/librdk_otlp.so"

FILES_${PN}-dev += "${includedir}/rdk_otlp_instrumentation.h \
                    ${libdir}/libopentelemetry*.so \
                    ${libdir}/pkgconfig \
                    ${libdir}/cmake"

# Runtime dependencies
RDEPENDS_${PN} += "libcurl protobuf"

# Provides - ensure package provides these
RPROVIDES_${PN} += "librdk_otlp.so librdk_otlp.so.1 librdk_otlp.so.1.0.0"

# Allow unversioned .so in runtime package
INSANE_SKIP_${PN} += "dev-so"
