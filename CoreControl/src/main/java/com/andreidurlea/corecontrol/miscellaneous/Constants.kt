package com.andreidurlea.corecontrol.miscellaneous

object Constants {
    const val INFINITY = Double.POSITIVE_INFINITY
    const val NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY

    const val TILE_LENGTH_INCH = 24.0// in inches
    const val TILE_LENGTH_CM = TILE_LENGTH_INCH * 2.54 // in centimeters

    const val FIELD_LENGTH_INCH = TILE_LENGTH_INCH * 6 // in inches
    const val FIELD_LENGTH_CM = FIELD_LENGTH_INCH * 2.54 // in centimeters

    /** The default interval to detect a double click event.
     * If two clicks occur within this interval, they are considered a double click, measured in
     * milliseconds. Default is `300ms`.
     */
    const val DEFAULT_DOUBLE_CLICK_INTERVAL_MS = 300L // in milliseconds

    const val DEFAULT_LOW_PASS_FILTER_ALPHA = 0.8 // Filter strength (0.0 to 1.0)

    // Compass Constants
    const val DEFAULT_CATMUL_ROM_TENSION = 0.5

    const val DEFAULT_RAMSETE_B = 2.0
    const val DEFAULT_RAMSETE_ZETA = 0.7

    const val DEFAULT_DISTANCE_TOLERANCE_INCH = 0.5 // in inches
    const val DEFAULT_HEADING_TOLERANCE_RAD = 0.07 // in radians

    const val DEFAULT_PATH_SEARCH_RESOLUTION = 0.005 // t increment for path projection

    const val DEFAULT_X_VELOCITY_TOLERANCE_INCH_S = 6.0 // in inches per second
    const val DEFAULT_Y_VELOCITY_TOLERANCE_INCH_S = 6.0 // in inches per second
    const val DEFAULT_HEADING_VELOCITY_TOLERANCE_RAD_S = 0.5 // in radians per second
}