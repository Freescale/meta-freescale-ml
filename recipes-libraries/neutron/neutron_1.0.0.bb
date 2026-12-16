# nooelint: oelint.var.bbclassextend
# Prebuilt i.MX 95/943 Neutron NPU firmware and driver; no host use.
SUMMARY = "The firmware, library and converter for i.MX Neutron NPU"
DESCRIPTION = "Prebuilt NXP software for the eIQ Neutron NPU of the i.MX 95 and i.MX 943: the NPU firmware, plus the static NeutronDriver library and headers that the TensorFlow Lite and LiteRT Neutron delegates build against. The SoC variant installed is selected by the machine."
HOMEPAGE = "https://github.com/nxp-imx/neutron"
BUGTRACKER = "https://github.com/nxp-imx/neutron/issues"
SECTION = "libs"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=bc649096ad3928ec06a8713b8d787eac"

SRC_URI = "${NEUTRON_SRC};branch=${SRCBRANCH}"
NEUTRON_SRC ?= "git://github.com/nxp-imx/neutron.git;protocol=https"
SRCBRANCH = "lf-6.12.34_2.1.0"
SRCREV = "2887d2dcf47eda7e3f20afe3c2c1f4d1a2970386"

CVE_PRODUCT = "nxp:neutron"

NEUTRON_TARGET = ""
NEUTRON_TARGET:mx943-nxp-bsp = "imx943"
NEUTRON_TARGET:mx95-nxp-bsp = "imx95"

do_install () {
    # install firmware
    install -d ${D}${nonarch_base_libdir}/firmware
    install -m 0644 ${S}/${NEUTRON_TARGET}/firmware/* ${D}${nonarch_base_libdir}/firmware/

    # install header files
    install -d ${D}${includedir}/neutron
    install -m 0644 ${S}/${NEUTRON_TARGET}/include/* ${D}${includedir}/neutron

    # install libraries
    install -d ${D}${libdir}
    cp --no-preserve=ownership -d ${S}/${NEUTRON_TARGET}/library/* ${D}${libdir}
}

# The packaged binaries have been stripped of debug info, so disable
# operations accordingly.
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_DEBUG_SPLIT = True
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_STRIP = True
# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_SYSROOT_STRIP = True

# Library file is unversioned
SOLIBS = ".so"
FILES_SOLIBSDEV = ""

FILES:${PN} += "${nonarch_base_libdir}/firmware/*"

# The firmware is a 32-bit RISC-V ELF that runs on the NPU, not the Cortex-A55 cores
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} = "arch"

COMPATIBLE_MACHINE = "(mx943-nxp-bsp|mx95-nxp-bsp)"
