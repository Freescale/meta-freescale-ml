# nooelint: oelint.var.bbclassextend
# Profiles the SoC's GPU via libgpuperfcnt and perf; target only.
SUMMARY = "A GStreamer NNstreamer pipelines real-time profiling plugin"
DESCRIPTION = "NNShark is a GStreamer tracer plugin, forked from GstShark, for real-time performance profiling of NNStreamer pipelines. Its tracers report figures such as processing time, latency, framerate, queue level and CPU, GPU, DDR and power usage."
HOMEPAGE = "https://github.com/nnstreamer/nnshark"
BUGTRACKER = "https://github.com/nnstreamer/nnshark/issues"
SECTION = "multimedia"

LICENSE = "GPL-2.0-only AND LGPL-2.1-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=e1caa368743492879002ad032445fa97 \
                    file://COPYING.LESSER;md5=66c40c88533cd228b5b85936709801c8"
DEPENDS = "\
    gstreamer1.0 \
    gstreamer1.0-plugins-bad \
    gstreamer1.0-plugins-base \
    gtk-doc-native \
    libgpuperfcnt \
    perf \
"

NNSHARK_SRC ?= "gitsm://github.com/nxp-imx/nnshark.git;protocol=https"
SRCBRANCH ?= "2023.11.imx"
SRC_URI = "${NNSHARK_SRC};branch=${SRCBRANCH}"
SRCREV = "cedca5ab20a0230042b7c14be1a00532f0387f1e"

CVE_PRODUCT = "nnstreamer:nnshark"

inherit pkgconfig autotools-brokensep

EXTRA_OECONF = "\
    --disable-graphviz \
    --disable-gtk-doc \
"

do_configure:prepend() {
    sh autogen.sh --noconfigure
}

PACKAGE_ARCH:imx-generic-bsp = "${MACHINE_SOCARCH}"

# libgpuperfcnt reads the counters of the i.MX GPUs.
COMPATIBLE_MACHINE = "(imxgpu)"

FILES:${PN} += "\
    ${libdir}/gstreamer-1.0/libgstsharktracers.so  \
    ${libdir}/gstreamer-1.0/libgstsharktracers.la \
"
