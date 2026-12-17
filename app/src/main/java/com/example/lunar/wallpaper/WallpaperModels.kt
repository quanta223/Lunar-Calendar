package com.example.lunar.wallpaper

import androidx.compose.runtime.Immutable
import com.example.lunar.model.SimpleDate

enum class WallpaperTheme(
  val id: String,
  val titleEn: String,
  val titleVi: String,
  val subtitleEn: String,
  val subtitleVi: String,
) {
  OBSERVATORY(
    id = "observatory",
    titleEn = "Celestial Observatory",
    titleVi = "Đài Thiên Văn Đêm",
    subtitleEn = "Midnight stars & orbital arcs",
    subtitleVi = "Bầu trời sao đêm & quỹ đạo vàng"
  ),
  LUNAR_NEW_YEAR(
    id = "tet",
    titleEn = "Lunar New Year (Tết)",
    titleVi = "Tết Nguyên Đán",
    subtitleEn = "Floating lanterns & spring blossoms",
    subtitleVi = "Đèn lồng rực rỡ & hoa mai hoa đào"
  ),
  MID_AUTUMN(
    id = "mid_autumn",
    titleEn = "Mid-Autumn Moon",
    titleVi = "Đêm Hội Trăng Rằm",
    subtitleEn = "Harvest full moon & lotus lanterns",
    subtitleVi = "Trăng tròn Trung Thu & hoa đăng"
  ),
  SPRING_BLOSSOM(
    id = "spring_blossom",
    titleEn = "Spring Dawn",
    titleVi = "Sắc Xuân Thanh Minh",
    subtitleEn = "Emerald mist & falling blossoms",
    subtitleVi = "Sương mai ngọc bích & cánh hoa xuân"
  ),
  SUMMER_SOLSTICE(
    id = "summer_solstice",
    titleEn = "Summer Twilight",
    titleVi = "Hoàng Hôn Hạ Chí",
    subtitleEn = "Amber horizon & solstice glow",
    subtitleVi = "Ánh dương hạ chí & sắc chiều ấm áp"
  ),
  WINTER_SOLSTICE(
    id = "winter_solstice",
    titleEn = "Winter Aurora",
    titleVi = "Đêm Đông Chí",
    subtitleEn = "Arctic cobalt & silver starlight",
    subtitleVi = "Bầu trời đông chí & ánh bạc cực quang"
  ),
  CUSTOM_PHOTO(
    id = "custom_photo",
    titleEn = "Your Photo",
    titleVi = "Ảnh Của Bạn",
    subtitleEn = "Picked from gallery",
    subtitleVi = "Ảnh chọn từ thư viện"
  );

  fun localizedTitle(isVi: Boolean): String = if (isVi) titleVi else titleEn
  fun localizedSubtitle(isVi: Boolean): String = if (isVi) subtitleVi else subtitleEn

  companion object {
    fun fromId(id: String?): WallpaperTheme =
      entries.firstOrNull { it.id == id } ?: OBSERVATORY

    fun fromIdOrNull(id: String?): WallpaperTheme? =
      entries.firstOrNull { it.id == id }
  }
}

enum class WallpaperVisibility(
  val id: String,
  val labelEn: String,
  val labelVi: String,
  val darkScrimAlpha: Float,
  val lightScrimAlpha: Float,
  val cardAlpha: Float,
) {
  SUBTLE("subtle", "Subtle", "Nhẹ nhàng", 0.68f, 0.78f, 0.92f),
  BALANCED("balanced", "Balanced", "Cân bằng", 0.44f, 0.62f, 0.86f),
  VIVID("vivid", "Vivid", "Rực rỡ", 0.22f, 0.42f, 0.78f);

  fun localizedLabel(isVi: Boolean): String = if (isVi) labelVi else labelEn

  companion object {
    fun fromId(id: String?): WallpaperVisibility =
      entries.firstOrNull { it.id == id } ?: BALANCED
  }
}

@Immutable
data class HolidayWallpaperMatch(
  val theme: WallpaperTheme,
  val isHolidayMatch: Boolean,
  val reasonEn: String,
  val reasonVi: String,
  val date: SimpleDate,
) {
  fun localizedReason(isVi: Boolean): String = if (isVi) reasonVi else reasonEn
}

@Immutable
data class WallpaperSettings(
  val selectedTheme: WallpaperTheme = WallpaperTheme.OBSERVATORY,
  val activeAppTheme: WallpaperTheme? = null,
  val visibility: WallpaperVisibility = WallpaperVisibility.BALANCED,
  val hasCustomPhoto: Boolean = false,
  val autoChangeOnHoliday: Boolean = false,
  val showMoonOverlay: Boolean = true,
  val lastAutoAppliedDateIso: String? = null,
)
