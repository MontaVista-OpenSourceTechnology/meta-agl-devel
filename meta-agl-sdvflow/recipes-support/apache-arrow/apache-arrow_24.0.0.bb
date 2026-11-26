SUMMARY = "Apache Arrow C++ and Parquet libraries"
HOMEPAGE = "https://arrow.apache.org/"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=4e951f342bcd258558cd2ef3abc96f0e"

SRC_URI = "git://github.com/apache/arrow.git;protocol=https;nobranch=1"
SRCREV = "31b4b6c0a0a7e7c117312d285541a21446675ec6"

inherit cmake pkgconfig

OECMAKE_SOURCEPATH = "${S}/cpp"
DEPENDS += "boost lz4 openssl rapidjson snappy thrift zlib zstd"

EXTRA_OECMAKE += " \
    -DARROW_DEPENDENCY_SOURCE=SYSTEM \
    -DARROW_PARQUET=ON \
    -DARROW_BUILD_SHARED=ON \
    -DARROW_BUILD_STATIC=OFF \
    -DARROW_MIMALLOC=OFF \
    -DARROW_COMPUTE=ON \
    -DARROW_FILESYSTEM=ON \
    -DARROW_JSON=ON \
    -DARROW_WITH_LZ4=ON \
    -DARROW_WITH_SNAPPY=ON \
    -DARROW_WITH_ZLIB=ON \
    -DARROW_WITH_ZSTD=ON \
    -DARROW_WITH_UTF8PROC=OFF \
    -DARROW_WITH_RE2=OFF \
    -DARROW_SIMD_LEVEL=NONE \
    -DARROW_RUNTIME_SIMD_LEVEL=NONE \
"

do_configure:append() {
    # Arrow exposes these flags through its runtime build-info API.
    sed -i '/^#define ARROW_CXX_COMPILER_FLAGS /c\#define ARROW_CXX_COMPILER_FLAGS ""' \
        ${B}/src/arrow/util/config_internal.h
}

do_install:append() {
    sed -i 's|${STAGING_LIBDIR}/|${libdir}/|g' ${D}${libdir}/pkgconfig/arrow.pc
}

FILES:${PN}-dbg += "${datadir}/arrow/gdb ${datadir}/gdb"
