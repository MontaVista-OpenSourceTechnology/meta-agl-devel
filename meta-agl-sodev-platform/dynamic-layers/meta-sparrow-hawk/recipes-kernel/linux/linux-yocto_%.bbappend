#
# Configures a generic arm64 kernel for agl-xen-default (aka dom0).
#
# Adapted from:
# meta-xt-common/meta-xt-dom0/recipes-kernel/linux/linux-generic-armv8.bbappend
# meta-rcar-demo/meta-xen-dom0/recipes-kernel/linux/linux-generic-armv8.bbappend
# meta-rcar-demo/meta-xen-domd/recipes-kernel/linux/linux-renesas_%.bbappend

FILESEXTRAPATHS:prepend:agl-xen-dom0 := "${THISDIR}/${PN}:"

# dom0 uses a full defconfig to force building a generic aarch64 kernel
SRC_URI:append:agl-xen-dom0 = " file://defconfig"
AGL_KCONFIG_FRAGMENTS_HARDWARE:agl-xen-dom0 = ""
SRC_URI:remove:agl-xen-dom0 = "file://sparrow_hawk.cfg"

# Ignore in-tree defconfig in favour of our supplied one for dom0
KBUILD_DEFCONFIG:agl-xen-dom0 = ""
KCONFIG_MODE:agl-xen-dom0 = "--allnoconfig"
# Our defconfig and the AGL kconfig fragments cover everything we
# explicitly want, so disable meta-virt's kmeta fragments, as they
# bring in a bunch of extra things.  This cannot be done with the
# SKIP_META_VIRT_KERNEL_INCLUDE variable from a bbappend due to
# parsing order, so override KERNEL_CACHE_FEATURES instead.
KERNEL_CACHE_FEATURES:agl-xen-dom0 = ""
# Also clear the other kernel feature variables that might drive
# unwanted extra configuration.
KERNEL_EXTRA_FEATURES:agl-xen-dom0 = ""
MACHINE_FEATURES:agl-xen-dom0 = ""

# Only build specific DTBs
KERNEL_DEVICETREE:agl-xen-dom0 = ""
