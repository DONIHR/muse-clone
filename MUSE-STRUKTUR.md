# Struktur asli aplikasi Muse — hasil baca kode APK

APK: `/root/uploads/muse-from-meta-19-0-0-18-147.apk` (`com.facebook.aura`, 19.0.0.18.147).
Metode: `dexdump` 7 dex (78.559 kelas, 290 navigation key), `aapt2 dump --values resources`
(491.720 baris), aset. **Bukan** dari screenshot.

## Peta menu (bukti: kelas + label resource)

| Menu (label asli) | Di mana letaknya | Kelas asli | Fungsi yang benar-benar ada (dari nama fungsi/komponen) |
|---|---|---|---|
| **Obrolan utama** | TAB, drawer kiri (halaman awal) | `header/view/HatchTabScreenKt` | `HatchTabScreen`, `HatchTabScreenLayout`, `rememberSidePanelLeadingButtonClick`; percakapan di `conversation/view/HatchConversationScreenKt` (sumber `HatchSourcesBottomSheetKt`, reaksi `HatchReactionPickerBottomSheetKt`, batal kirim `HatchUnsendNuxSheetKt`, obrolan selingan `HatchArchivedSideChatsScreenKt`, lampiran `composer/camera/HatchCameraScreenKt`, web widget `richcontent/HatchWidgetWebViewKt`) |
| **Kabar** | TAB, drawer kiri | `feed/view/FeedTabScreenKt` | `FeedTabScreen`, `FeedList`, `FeedPost`, `FeedOpeningUnitOverlay`, `FeedCarouselContentType`, `FEED_INSTRUCTIONS_CARD_ID` (kartu arahan prompt personalisasi), `FeedLoadingState`; teks: "Kabar Anda… otomatis diperbarui tiga kali sehari", "Setiap pengeditan pada prompt ini berlaku untuk postingan mendatang" |
| **Ide** | TAB, drawer kiri | `ideas/view/HatchIdeasTabScreenKt` | `IdeaListRow`, `IdeaRowIcon`, `IdeaRowText`, `IdeasListTitle`, `IdeaSwipeActionsKt` (geser → dismiss, `IDEA_DISMISS_TIMEOUT_MS`), `IdeaContextMenuKt`, `IdeaReportSheetKt`, `ExploreIdeaCardDetailSheetKt`, `IdeasEmptyStateKt` |
| **Sasaran** | TAB, drawer kiri | `library/view/HatchGoalsTabScreenKt` | `GoalsPageHeader`, `CreateGoalHeader`, `AddGoalSection`, `GoalRow`/`GoalWithSubGoals`/`SubGoalList` (drag-reorder `rememberGoalDragState`), `GoalsOverflowMenu` (ubah/hapus/bagikan), `TrackingSectionHeader`, `GoalsCompletedScreenKt`, `GoalDetailScreenKt`, `GoalDiscussionKt` |
| **Galeri** | TAB, drawer kiri | `library/view/HatchLibraryTabScreenKt` (`ARTIFACTS_TAB_INDEX`) | `ArtifactGridCell` (grid `GRID_COLUMNS`/`GRID_MIN_CELL_WIDTH`), `ArtifactListItem`, `ArtifactSectionHeader`, `LibraryItemContextMenu`, `ArtifactsDetailScreenKt`, `MediaGalleryScreenKt`, `LibraryTabEmptyState` |
| **Konektor** | LAINNYA, drawer kiri | `pairs/ConnectionsTabScreenKt` | `ConnectionsRow` (avatar + `ConnectionsConnectChip`), `ConnectionsGroupTile`, `ConnectionsMore`, `ConnectionsNullState` (+share), `ConnectionsPullToRefresh`, `ConnectionsEarlyAccessBadge`, `ConnectionsOlderActivity`, `rememberConnectionsShareAction` |
| **Buat ruang** | LAINNYA, drawer kiri (aksi, bukan tab) | `spaces/view/SpaceTabRootScreenKt`, `SpaceMenuSheetKt`, `spaces/menu/SpaceRenameDialogKt`, `spaces/share/SpaceShareLinkSheetKt`, `pairs/SpaceCollaboratorPickerScreenKt` | ruang bersama: ubah nama, bagikan tautan, undang kolaborator, pindahkan ke galeri/bilah sisi, sematkan |
| **Cari** | bawah drawer, bukan tab | `conversation/search/HatchSearchViewEffectsKt`, `SearchResultsListStateKt`, `HatchSearchRepositoryJsonKt` | pencarian percakapan/isi |

Sections drawer: **TAB** (5 di atas) dan **LAINNYA** (Konektor, Buat ruang) — label
`Obrolan utama`, `Kabar`, `Ide`, `Sasaran`, `Galeri`, `Konektor`, `Buat ruang`, `Cari`
terverifikasi ada di tabel string resource (0x7f120181–0x7f12018b dst.).

## Layar lain yang terbukti ada di kode (bukan tebakan)

- Agent/browser: `navigation/key/AgentComputerScreenKey`, `AgentComputerTakeOverScreenKey`,
  `AgentPermissionDecisionSheetKey`, `AgentPermissionHistoryDetailsSheetKey`,
  `AgentPermissionTaskDetailsSheetKey`, `AgentPermissionMessageEditorScreenKey` → agen
  menggerakkan komputer, minta izin, riwayat izin, editor pesan izin.
- Cloud browser Muse: `assets/vmvnc/novnc-rfb.js` + `vnc.html` → stream VNC dari VM server.
- Setelan: `appappearance/HatchAppAppearanceSettingsScreenKt`, `HatchRichFormatFullScreenKt`,
  `ActivationSettingsScreenKey`, `ActivePermissionsScreenKey`, modellock/`HatchModelLockSupportSheetKt`.
- Peta & tempat: `maps/HatchFullscreenMapScreenKt`, `HatchPlaceDetailsSheetKt`.
- Gadget/Home Link: `partners/gadgets/...` (`HatchLinkPairingSheetKt`, order sheet).
- Checkout/dompet: `checkout/ui/HatchFormSheetKt`, `HatchSelectableListSheetKt`.
- Kamera & composer: `composer/camera/HatchCameraScreenKt`, `HatchCameraDialogKt`.

## Kesimpulan untuk replika (MusesAI)

1. Navigasi Muse = **drawer kiri** (bukan bottom bar): dua section TAB/LAINNYA + Cari.
2. Lima tujuan TAB dan dua tujuan LAINNYA persis seperti tabel di atas.
3. Model tetap milik provider pengguna; yang diganti hanya bagian server Meta
   (VM browser → WebView lokal, feed/agenda/konektor → data lokal).