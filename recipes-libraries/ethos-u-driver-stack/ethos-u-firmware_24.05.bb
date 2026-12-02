# nooelint: oelint.var.bbclassextend
# Cortex-M33 firmware for the i.MX 93 NPU; nothing runs on the host.
SUMMARY = "The firmware of Cortex(R)-M33 for Arm(R) Ethos(TM)-U NPU"
DESCRIPTION = "Prebuilt firmware for the Cortex-M33 core of the i.MX 93, which runs the Arm Ethos-U core driver and serves NPU inference requests from Linux. It is built from Arm's Ethos-U core software and the NXP MCUXpresso SDK, with one binary per board variant."
HOMEPAGE = "https://github.com/nxp-imx/ethos-u-firmware"
BUGTRACKER = "https://github.com/Freescale/meta-freescale-ml/issues"
SECTION = "firmware"
LICENSE = "Apache-2.0 AND BSD-3-Clause AND GPL-2.0-only"
LIC_FILES_CHKSUM = "\
    file://LICENSE.txt;md5=e3fc50a88d0a364313df4b21ef20c29e \
    file://LICENSE-GPL-2.0.txt;md5=b234ee4d69f5fce4486a80fdaf4a4263 \
    file://LICENSE-BSD-3.txt;md5=0858ec9c7a80c4a2cf16e4f825a2cc91 \
"

SRC_URI = "${ETHOS_U_FIRMWARE_SRC};branch=${SRCBRANCH}"
ETHOS_U_FIRMWARE_SRC ?= "git://github.com/nxp-imx/ethos-u-firmware.git;protocol=https"
SRCBRANCH = "lf-6.12.34_2.1.0"
SRCREV = "79362654c657575920a0ef3dfc3d346f63114db8"

CVE_PRODUCT = "nxp:ethos-u-firmware"

ETHOS_U_FIRMWARE = "ethosu_firmware"
ETHOS_U_FIRMWARE:imx93-9x9-lpddr4-qsb = "ethosu_firmware_9x9"
ETHOS_U_FIRMWARE:imx93-11x11-lpddr4x-evk = "ethosu_firmware_11x11"
ETHOS_U_FIRMWARE:imx93-14x14-lpddr4x-evk = "ethosu_firmware_14x14"

do_install () {
    install -d ${D}${nonarch_base_libdir}/firmware
    install -m 0644 ${S}/${ETHOS_U_FIRMWARE} ${D}${nonarch_base_libdir}/firmware/ethosu_firmware
}

FILES:${PN} += "${nonarch_base_libdir}/firmware/*"

# The firmware is a 32-bit Arm ELF for the Cortex-M33, not the Cortex-A55 cores
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} = "arch"

COMPATIBLE_MACHINE = "(mx93-nxp-bsp)"
