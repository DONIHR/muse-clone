# Peta fitur Muse dari kode APK — apa, di mana, untuk apa

Sumber tunggal: `/root/uploads/muse-from-meta-19-0-0-18-147.apk`. Semua nama di bawah ini
diambil dari `dexdump` (78.559 kelas; 290 `navigation/key/*ScreenKey`) dan
`aapt2 dump resources` (253.453 baris). Tidak ada yang disimpulkan dari screenshot.

Legenda status: **ADA** = sudah ada di APK MusesAI · **SEBAGIAN** = versi lokal sederhana ·
**BELUM** = belum dibuat · **SERVER** = mustahil tanpa server Meta (bukan fitur klien).

## 1. Kabar — `com/facebook/aura/feed` (487 kelas, 131 komponen) — TAB

| Fitur asli (komponen kode) | Kegunaan | Status |
|---|---|---|
| `FeedInstructionsCardHeader/Prompt/CardPrompt/PromptField/Buttons/ActionButton/EditCard`, `FeedPromptPreview`, `FeedStatusSheet`, `FeedSetupStatus` | kartu arahan: user menulis prompt, Kabar dibuat mengikuti arahan itu; ada mode edit + pratinjau prompt; sheet status penyiapan | **SEBAGIAN** (kartu arahan + prompt + tombol buat; edit/pratinjau belum) |
| `FeedHeading`, `FeedPost`, `FeedUnitKicker`, `FeedUnitBody`, `FeedUnitGlyph`, `FeedUnitIdeaAction`, `FeedUnitListItem`, `FeedUnitRow`, `FeedMetadataText`, `FeedPostInformationButton`, `FeedUnitWhyReasonHeader`, `FeedUnitUfi` | satu postingan Kabar: kicker (label kecil), badan teks, ikon, tombol informasi "kenapa ini muncul", aksi cepat ke Ide, tombol like/dislike | **SEBAGIAN** (kicker + badan + hapus; info/like/why-reason belum) |
| `FeedCarouselContentType`, `CarouselItemSize/Gap/PlayButtonSize`, `FeedHeroImageAttachment`, `FeedVideoAttachment`, `FeedVideoControlButton` | postingan bisa berisi carousel gambar/video dengan hero image + kontrol putar | **BELUM** (butuh media dari hasil agen) |
| `FeedRevealCornerRadius/Spacing`, `FeedDividerHeight`, `FeedGlowTopLift`, `FeedEditTopSpacing` | geser untuk membuka (reveal) aksi di kartu, efek glow di atas daftar | **BELUM** |
| `FeedNavigationEffects`, `FeedOpeningUnitOverlay`, `FeedLoadingState`, `FeedListWithReveal` | animasi navigasi, overlay unit yang dibuka, shimmer saat memuat | **ADA** (shimmer/skeleton saat memuat) |

## 2. Ide — `com/facebook/aura/ideas` (420 kelas, 61 komponen) — TAB

| Fitur asli | Kegunaan | Status |
|---|---|---|
| `IdeaRowSwipeContainer`, `IdeaCardActions`, `SwipeIconSize`, `SwipeSettleSpec`, `IdeaDismissFadeSpec/ShrinkSpec` | geser baris Ide → aksi cepat (suka / tidak tertarik), kartu mengecil lalu hilang (`IDEA_DISMISS_TIMEOUT_MS`) | **BELUM** |
| `IdeaContextMenu`, `IdeaReportSheet`, `IdeaReportViewModel` | menu tahan-lama: laporkan ide, alasan laporan | **SEBAGIAN** (`IdeaMenuSheet` + `IdeaReportSheet`) |
| `ExploreIdeaCardDetailSheet`, `IdeaCardDetailBody`, `IdeaCardThumbnailRow`, `IdeaDetailCta`, `IdeaIncludedToggleRow`, `MoreLikeThisFill`, `NotInterestedFill` | sheet detail ide: isi, thumbnail, tombol kerjakan, toggle "sertakan", lebih seperti ini / tidak tertarik | **SEBAGIAN** (`IdeaDetailSheet`; toggle/thumbnail belum) |
| state: `INITIAL/LOADING/LOADED/ACCEPTED/EXECUTING/SUCCESS/FAILED/QUEUED/DISMISSED/SENDING/REPORTED/CLOSED` | ide punya siklus eksekusi (dikerjakan → berjalan → berhasil/gagal) | **SEBAGIAN** (tap → masuk chat & dijalankan) |
| `IdeasEmptyState`, `IdeasListTitle`, `IdeasSectionDivider` | kondisi kosong + judul bagian | **ADA** |

## 3. Sasaran & Galeri — `com/facebook/aura/library` (1006 kelas, 120 komponen) — TAB

Bukti satu layar dua sub-tab: `HatchLibraryTabScreen` punya `ARTIFACTS_TAB_INDEX` dan
`GoalsTabScreen`/`HatchGoalsTabScreen` dipakai bersama `ArtifactGridCell`.

| Fitur asli | Kegunaan | Status |
|---|---|---|
| `GoalsPageHeader`, `GoalsSectionDivider`, `GoalCategoryRow` (kategori `CAREER/HEALTH/INTERESTS/FEED/IDEAS`), `GoalCollapsibleSection` | halaman Sasaran: header, pengelompokan, kategori, bagian yang bisa dilipat | **SEBAGIAN** (bagian SASARAN/SELESAI; kategori belum) |
| `GoalRow`, `GoalWithSubGoals`, `GoalSubgoalsSection`, `GoalSubgoalRow`, `GoalSubgoalRow` + `rememberGoalDragState` | satu sasaran bisa punya **sub-sasaran** dan bisa diurut ulang dengan drag | **BELUM** |
| `GoalCheckbox`, `GoalListItemRow`, `GoalRowLeadingIcon`, `GoalRowTitle`, `GoalsDotPulsingIndicator` | centang selesai, titik berdenyut saat proses | **ADA** (centang; titik berdenyut belum) |
| `GoalRowOverflowMenu`, `GoalRowContextMenu`, `GoalsOverflowMenu`, `GoalRenameDialog`, `GoalDeleteConfirmationDialog`, `GoalCronOverflowMenu` | menu: ubah nama, hapus (dengan konfirmasi), **jadwal (cron)** | **BELUM** |
| `GoalDetailScreen`, `GoalActivitySection`, `GoalActivityItem`, `GoalArtifactsSection`, `GoalArtifactRow`, `GoalAssociationUi` | layar detail: aktivitas, artefak terkait, asosiasi ide | **SEBAGIAN** (`GoalDetailPane`) |
| `GoalsCompletedScreen`, `CompletedGoalRow`, `CompletedGoalsMonthHeader`, `CompletedGoalsTitle` | daftar "Sasaran yang selesai", dikelompokkan per bulan | **SEBAGIAN** (`GoalsCompletedPane`; grup bulan belum) |
| `ArtifactGridCell`, `GRID_COLUMNS`, `GRID_MIN_CELL_WIDTH`, `ArtifactListItem`, `ArtifactSectionHeader`, `DocumentThumbnail`, `DocumentArtifactIcon`, `DocumentArtifactIcon` | Galeri: tampilan **grid / daftar**, thumbnail dokumen, header bagian | **ADA** (grid + daftar, toggle teruji runtime) |
| `ArtifactsDetailScreen`, `ArtifactFileViewer`, `HatchGridDetailScreen`, `HatchDocumentCard`, `LibraryItemContextMenu`, `LibraryOverflowMenu`, `LibraryTabEmptyState` | layar detail artefak: viewer file/dokumen, menu konteks, kondisi kosong | **SEBAGIAN** (`ArtifactDetailPane` + grid/daftar) |
| `MediaGalleryScreen`, `MediaSection` | galeri media hasil agen | **BELUM** |

## 4. Obrolan utama — `com/facebook/aura/header` + `conversation` (3242 kelas, 535 komponen) — TAB

| Fitur asli | Kegunaan | Status |
|---|---|---|
| `HatchTabScreen`, `HatchTabScreenLayout`, `rememberSidePanelLeadingButtonClick`, `SidePanelButtonViewModel`, `navigation/HatchSidePanelContentKey`, `SidePanelPagesKt` | tab utama = percakapan + tombol yang membuka **panel samping** (bukan nav bawah) | **ADA** (drawer dengan tombol ☰) |
| `Composer`, `ComposerLaunchEffect/RequestEffect`, `ComposerScrimHoldPower`, `AttachmentCap`, `ChipMenuButton` | kolom kirim: lampiran, chip menu (model/alat), scrim saat fokus | **SEBAGIAN** (lampiran masih kosong) |
| `CompactAudioWaveform`, `ActiveCompactAudioWaveform`, `ActiveInlineAudioSeekBar`, `CompactAudioPlayPauseButton`, `ConversationAudioMiniPlayerOverlay`, `CompactUnreadDot` | pesan suara bentuk gelombang, pemutar mini, titik belum dibaca | **BELUM** (dikte suara sudah) |
| `HatchSourcesBottomSheetKt` (`SourcesBottomSheet`), `AgentMessageContentTypes` | daftar **sumber/langkah** yang dipakai agen untuk menjawab | **BELUM** (aktivitas ada, sheet sumber belum) |
| `HatchReactionPickerBottomSheetKt`, `BubbleInnerPadding`, `BubbleMinWidth`, `BubbleWidthRatio` | reaksi emoji pada pesan, metrik gelembung | **BELUM** |
| `HatchUnsendNuxSheetKt` | batalkan kirim + edukasi | **BELUM** |
| `HatchArchivedSideChatsScreenKt`, `HatchArchivedSideChats` | "Obrolan selingan" yang diarsipkan | **BELUM** |
| `HatchConversationScreenKt`, `HatchFeedbackSheetKt`, `HatchFlightOfferDetailsSheetKt`, `HatchPhoneNumberActionDialogKt`, `HatchWidgetWebViewKt`, `AvatarShareAnimation`, `ConversationHapticsEffect` | layar percakapan, feedback, kartu domain (tiket pesawat), web widget dalam pesan, animasi avatar saat berbagi | **SEBAGIAN** (layar percakapan; kartu domain butuh server) |

## 5. Konektor — `com/facebook/aura/pairs` (1584 kelas, 191 komponen) — LAINNYA

| Fitur asli | Kegunaan | Status |
|---|---|---|
| `ConnectionsAddScreen`, `ConnectionsAddEmpty`, `ConnectionsAddLoaded`, `ConnectionsAddPermissionRow`, `ConnectionsSuggestionRow`, `ConnectionsSuggestionAction`, `ConnectionsSearchEntry` | layar tambah koneksi: cari orang, saran, pilih izin saat menambah | **BELUM** |
| `ConnectionsRow`, `ConnectionsRowItem`, `ConnectionsConnectChip`, `ConnectionsAvatar`, `ConnectionsGroupTile`, `ConnectionsEarlyAccessBadge` | baris koneksi: avatar, status, chip "Sambungkan", grup, lencana akses awal | **ADA** (avatar+chip; lencana/grup belum) |
| `ConnectionsPermissionMenu`, `ConnectionsPermissionRow/Text`, `ConnectionsAddPermissionScreen`, `ConnectionsEditPermissionScreen`, `ConnectionsPermissionsUnavailable` | izin per koneksi: apa yang boleh diketahui/dibagikan | **BELUM** |
| `ConnectionsShareScreen`, `ConnectionsShareList`, `ConnectionsShareRow`, `ConnectionsShareButton`, `ConnectionsCopyInviteLinkButton`, `ConnectionsShareLinkFooter`, `ConnectionsShareStatusScreen` | bagikan tautan undangan / item ke koneksi, status pengiriman | **BELUM** |
| `ConnectionsActivityItem/Header/Detail/Menu`, `ConnectionsOlderActivity`, `ConnectionsPullToRefresh`, `ConnectionsActivitySeenStore` | aktivitas koneksi (siapa membagikan apa), tandai sudah dibaca, tarik untuk segarkan | **BELUM** |
| `ConnectionsPersonMenu`, `ConnectionsRemoveDialog`, `ConnectionsReceivedItemScreen`, `ConnectionsSentMenu`, `ConnectionsRequestButtons`, `ConnectionsOpenChatButton`, `ConnectionsEditInChatButton`, `ConnectionsCollaboratingRow/Section`, `ConnectionsGuidanceSection`, `ConnectionsStatusCard/Row`, `ConnectionsNullState(+ShareButton)`, `ConnectionsUnavailableMessage` | menu orang: hapus koneksi (konfirmasi), permintaan masuk/keluar, buka obrolan, panduan, kondisi kosong dengan tombol bagikan | **SEBAGIAN** (hapus ada; sisanya belum) |

## 6. Buat ruang — `com/facebook/aura/spaces` (1174 kelas, 147 komponen) — LAINNYA (aksi)

| Fitur asli | Kegunaan | Status |
|---|---|---|
| `HatchSpaceTabScreen`, `PeerSpaceScreen`, `PeerSpaceTabScreen`, `HatchSpaceBuildingView` (status `PLANNING/BUILDING/CONSTRUCTING/POLISHING/READY/INTERRUPTED/PUBLISHED`) | ruang sebagai proyek bersama dengan status pembangunan | **BELUM** |
| `PeerSpaceMenuSheet`, `PeerSpaceLeaveDialog`, `DeleteSpaceConfirmationDialog`, `MoveSpacePlacementConfirmationDialog`, `SpaceRenameDialogKt` | menu ruang: keluar, hapus, pindahkan (galeri/bilah sisi), ubah nama | **BELUM** |
| `PeerSpaceCollaboratorsSheet/Header/Row/Avatar/Loading/Message`, `SpaceCollaboratorPickerScreenKt` | undang & kelola kolaborator | **BELUM** |
| `HatchPublishSpaceSheet`, `PublishSpaceSheet`, `ConfirmPublishContent`, `ConfirmUnpublishContent`, `DisclosureCategoryRow`, `PolicyRefusedContent`, `HatchSharedContentScreen` | terbitkan hasil ruang ke publik/berbagi, kategori pengungkapan, konten yang ditolak kebijakan | **BELUM** |

## 7. Agen & izin — `com/facebook/aura/agent*` (1526 kelas, 333 komponen) + `navigation/key/Agent*`

| Fitur asli | Kegunaan | Status |
|---|---|---|
| `AgentComputerScreenKey`, `AgentComputerTakeOverScreenKey`, `AgentComputerApprovalBanner`, `assets/vmvnc/novnc-rfb.js` + `vnc.html` | agen menjalankan **komputer** (VM server Meta, distream VNC), user bisa ambil alih | **SEBAGIAN** (di MusesAI: WebView di HP + Ambil alih) |
| `AgentPermissionDecisionSheet`, `ApprovalDecisionButtons`, `AgentPermissionApprovalHeader`, `AgentPermissionPurposeCard`, `AgentPermissionReviewText` | sheet keputusan izin: kenapa diminta, apa yang akan dilakukan, tombol setujui/tolak | **SEBAGIAN** (kartu izin inline; sheet belum) |
| `ActivePermissionsScreen`, `ActivePermissionRow/SectionHeader/ModeControl/ModeLabel/Details`, `ActivePermissionAction(+Spinner)` | **layar izin aktif**: mode izin + daftar izin per domain (browser, konektor, checkout, kalender, kontak) | **BELUM** |
| `AgentPermissionHistoryDetailsSheet`, `ActionedApprovalRow`, `ApprovalsSectionHeader` | riwayat izin yang pernah diberikan/ditolak | **BELUM** |
| `AgentPermissionTaskDetailsSheet`, `AgentPermissionInlineRequestPreview` | rincian tugas yang sedang dijalankan agen | **BELUM** |
| `AgentPermissionMessageEditorScreen` | editor pesan yang dikirim agen atas nama user | **BELUM** |
| `ApprovalCardScaffold`, `ApprovalBrowserScreenshot`, `ApprovalCheckoutCardPrompts`, `ApprovalCredentialAccountPicker/Chooser/Status`, `BrowserTaskConfirmationApprovalCard/Preview/RichCard`, `BrowserTaskActionPill`, + kartu domain (`CarRentalReservation*`, `BrowserCheckoutRichCard`, …) | kartu persetujuan khusus domain: checkout, kredensial akun, reservasi, konfirmasi tugas browser | **SERVER** (butuh integrasi Meta) |

## 8. Panel samping & Cari — `header/api/SidePanel*`, `conversation/search`

| Fitur asli | Kegunaan | Status |
|---|---|---|
| `SidePanelCardContributor/Provider`, `SidePanelHeaderAction*`, `SidePanelHeaderTitle*`, `SidePanelUpsell*` | panel samping: kartu yang disumbang tiap modul, judul & aksi header, kartu upsell langganan | **SEBAGIAN** (daftar TAB/LAINNYA + judul; kartu modul belum) |
| `HatchSearchRepositoryJsonKt`, `HatchSearchViewEffectsKt`, `SearchResultsListStateKt` | pencarian isi percakapan | **ADA** (menyaring obrolan/sasaran/galeri/kabar) |
| `SidePanelOpenGestureKt`, `conversation/view/SidePanelMode` | buka panel dengan gestur, mode panel | **BELUM** (tombol ☰ sudah) |

## 9. Tampilan & tema — `appappearance` (83 kelas, 19 komponen)

| Fitur asli | Kegunaan | Status |
|---|---|---|
| `AppAppearanceModeSection` (`SYSTEM/LIGHT/DARK`) | pilih mode terang/gelap/sistem | **BELUM** (selalu gelap) |
| `ChatThemeSection`, `AvatarAppearanceSection`, `AvatarBackgroundRow`, `AvatarSizeRow`, `PreviewAvatarPill` | tema obrolan + tampilan avatar dengan pratinjau | **BELUM** |
| `CodeFullScreen`, `MermaidFullScreen`, `ZoomableMermaidContent`, `TableFullScreen`, `HatchRichFormatFullScreenKt` | balok kode/diagram/format kaya dibuka penuh | **BELUM** |
