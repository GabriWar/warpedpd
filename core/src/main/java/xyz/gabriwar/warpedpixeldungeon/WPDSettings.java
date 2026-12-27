/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package xyz.gabriwar.warpedpixeldungeon;

import xyz.gabriwar.warpedpixeldungeon.audio.RoomAcoustics;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.messages.Languages;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameSettings;
import com.watabou.utils.Point;

import java.util.Locale;

public class WPDSettings extends GameSettings {
	
	//Version info
	
	public static final String KEY_VERSION      = "version";
	
	public static void version( int value)  {
		put( KEY_VERSION, value );
	}
	
	public static int version() {
		return getInt( KEY_VERSION, 0 );
	}
	
	//Display
	
	public static final String KEY_FULLSCREEN	= "fullscreen"; //used to hide navbars on mobile
	public static final String KEY_LANDSCAPE	= "force_landscape";
	public static final String KEY_ZOOM			= "zoom";
	public static final String KEY_BRIGHTNESS	= "brightness";
	public static final String KEY_GRID 	    = "visual_grid";
	public static final String KEY_CAMERA_FOLLOW= "camera_follow";
	public static final String KEY_SCREEN_SHAKE = "screen_shake";
	
	public static void fullscreen( boolean value ) {
		put( KEY_FULLSCREEN, value );
		
		WarpedPixelDungeon.updateSystemUI();
	}
	
	public static boolean fullscreen() {
		return getBoolean( KEY_FULLSCREEN, true );
	}

	public static void landscape( boolean value ){
		put( KEY_LANDSCAPE, value );
		((WarpedPixelDungeon)WarpedPixelDungeon.instance).updateDisplaySize();
	}

	public static boolean landscape(){
		return getBoolean(KEY_LANDSCAPE, false);
	}
	
	public static void zoom( int value ) {
		put( KEY_ZOOM, value );
	}
	
	public static int zoom() {
		return getInt( KEY_ZOOM, 0 );
	}
	
	public static void brightness( int value ) {
		put( KEY_BRIGHTNESS, value );
		GameScene.updateFog();
	}
	
	public static int brightness() {
		return getInt( KEY_BRIGHTNESS, 0, -2, 2 );
	}
	
	public static void visualGrid( int value ){
		put( KEY_GRID, value );
		GameScene.updateMap();
	}
	
	public static int visualGrid() {
		return getInt( KEY_GRID, 0, -1, 2 );
	}

	//how plainly the floors below show through a chasm (GameScene.BelowGround): -2 clear ... 2 faint.
	//0 is the look the game always had; a fainter view leaves the chasm's edges easier to see
	public static final String KEY_BELOW_VIEW = "below_view";

	public static void belowView( int value ){
		put( KEY_BELOW_VIEW, value );
		GameScene.updateBelowView();
	}

	public static int belowView() {
		return getInt( KEY_BELOW_VIEW, 0, -2, 2 );
	}

	/**
	 * A haze's strength (0 none ... 1 a flat wash of its colour) at a slider level: unchanged at 0,
	 * pulled down towards none on the clear side, and up towards the full wash on the faint side,
	 * where the ground below goes from a dim picture to a flat shade and the rim is plain to see.
	 */
	public static float belowFade( float strength, int level ){
		switch (Math.max( -2, Math.min( 2, level ))){
			case -2:  return strength * 0.4f;
			case -1:  return strength * 0.7f;
			case 1:   return strength + (1f - strength) * 0.4f;
			case 2:   return strength + (1f - strength) * 0.75f;
			default:  return strength;
		}
	}

	public static void cameraFollow( int value ){
		put( KEY_CAMERA_FOLLOW, value );
	}

	public static int cameraFollow() {
		return getInt( KEY_CAMERA_FOLLOW, 4, 1, 4 );
	}

	public static void screenShake( int value ){
		put( KEY_SCREEN_SHAKE, value );
	}

	public static int screenShake() {
		return getInt( KEY_SCREEN_SHAKE, 2, 0, 4 );
	}
	
	//Interface

	public static final String KEY_UI_SIZE 	    = "full_ui";
	public static final String KEY_SCALE		= "scale";
	public static final String KEY_QUICK_SWAP	= "quickslot_swapper";
	public static final String KEY_FLIPTOOLBAR	= "flipped_ui";
	public static final String KEY_FLIPTAGS 	= "flip_tags";
	public static final String KEY_BARMODE		= "toolbar_mode";
	public static final String KEY_SLOTWATERSKIN= "quickslot_waterskin";
	public static final String KEY_SUNDIAL      = "sundial";
	public static final String KEY_SYSTEMFONT	= "system_font";
	public static final String KEY_VIBRATION    = "vibration";

	public static final String KEY_GAMES_SORT    = "games_sort";

	//0 = mobile, 1 = mixed (large without inventory in main UI), 2 = large
	public static void interfaceSize( int value ){
		put( KEY_UI_SIZE, value );
	}

	public static int interfaceSize(){
		int size = getInt( KEY_UI_SIZE, DeviceCompat.isDesktop() ? 1 : 0 );
		if (size > 1) size = 1;
		if (size > 0){
			//force mobile UI if there is not enough space for full UI
			float wMin = Game.width / PixelScene.MIN_WIDTH_FULL;
			float hMin = Game.height / PixelScene.MIN_HEIGHT_FULL;
			if (Math.min(wMin, hMin) < 2*Game.density){
				size = 0;
			}
		}
		return size;
	}

	public static void scale( int value ) {
		put( KEY_SCALE, value );
	}

	public static int scale() {
		return getInt( KEY_SCALE, 0 );
	}
	
	public static void quickSwapper(boolean value ){ put( KEY_QUICK_SWAP, value ); }
	
	public static boolean quickSwapper(){ return getBoolean( KEY_QUICK_SWAP, true); }
	
	public static void flipToolbar( boolean value) {
		put(KEY_FLIPTOOLBAR, value );
	}
	
	public static boolean flipToolbar(){ return getBoolean(KEY_FLIPTOOLBAR, false); }
	
	public static void flipTags( boolean value) {
		put(KEY_FLIPTAGS, value );
	}
	
	public static boolean flipTags(){ return getBoolean(KEY_FLIPTAGS, false); }
	
	public static void toolbarMode( String value ) {
		put( KEY_BARMODE, value );
	}
	
	public static String toolbarMode() {
		return getString(KEY_BARMODE, PixelScene.landscape() ? "GROUP" : "SPLIT");
	}

	public static void quickslotWaterskin( boolean value ){
		put( KEY_SLOTWATERSKIN, value);
	}

	public static boolean quickslotWaterskin(){
		return getBoolean( KEY_SLOTWATERSKIN, true );
	}

	public static void sundial( boolean value ){
		put( KEY_SUNDIAL, value );
	}

	public static boolean sundial(){
		return getBoolean( KEY_SUNDIAL, true );
	}

	public static void systemFont(boolean value){
		put(KEY_SYSTEMFONT, value);
	}

	public static boolean systemFont(){
		return getBoolean(KEY_SYSTEMFONT, Languages.requiresSmoothFont(language()));
	}

	public static void vibration(boolean value){
		put(KEY_VIBRATION, value);
	}

	public static boolean vibration(){
		return getBoolean(KEY_VIBRATION, true);
	}

	public static String gamesInProgressSort(){
		return getString(KEY_GAMES_SORT, "level");
	}

	public static void gamesInProgressSort(String value){
		put(KEY_GAMES_SORT, value);
	}

	//Game State
	
	public static final String KEY_LAST_CLASS	= "last_class";
	public static final String KEY_CHALLENGES	= "challenges";
	public static final String KEY_CUSTOM_SEED	= "custom_seed";
	public static final String KEY_LAST_DAILY	= "last_daily";
	public static final String KEY_INTRO		= "intro";

	public static final String KEY_SUPPORT_NAGGED= "support_nagged";
	public static final String KEY_VICTORY_NAGGED= "victory_nagged";
	public static final String KEY_VAULT_INJURE_WARNS = "vault_injure_warns";
	
	//debug-only overlay inspector (debug/SpriteInspector), toggle only shown on INDEV builds
	public static final String KEY_INSPECTOR = "inspector";

	public static void inspector( boolean value ) {
		put( KEY_INSPECTOR, value );
	}

	public static boolean inspector() {
		return getBoolean( KEY_INSPECTOR, false );
	}

	//unlocked by holding the WPD avatar in the credits for 5s; reveals debug settings
	public static final String KEY_DEBUG_UNLOCKED = "debug_unlocked";

	public static void debugUnlocked( boolean value ) {
		put( KEY_DEBUG_UNLOCKED, value );
	}

	public static boolean debugUnlocked() {
		return getBoolean( KEY_DEBUG_UNLOCKED, false );
	}

	public static final String KEY_SUPPORTER = "supporter";

	//set on a verified store donation or restore; Ko-fi support can't be verified
	//in-game, so this only tracks store builds
	public static void supporter( boolean value ) {
		put( KEY_SUPPORTER, value );
	}

	public static boolean supporter() {
		return getBoolean( KEY_SUPPORTER, false );
	}

	//a thank-you owed to a new supporter: kept until they close the window, because
	//the store sheet closing can resize the surface and rebuild the scene under it
	public static final String KEY_THANKS_TIER = "supporter_thanks_tier";
	public static final String KEY_THANKS_NAME = "supporter_thanks_name";
	public static final String KEY_SUPPORTER_DISCORD = "supporter_discord_told";

	public static void supporterThanks( int tier, String tierName ){
		put( KEY_THANKS_TIER, tier );
		put( KEY_THANKS_NAME, tierName == null ? "" : tierName );
	}

	public static int supporterThanksTier() {
		return getInt( KEY_THANKS_TIER, 0, 0, 3 );
	}

	public static void supporterDiscordTold( boolean value ) {
		put( KEY_SUPPORTER_DISCORD, value );
	}

	public static boolean supporterDiscordTold() {
		return getBoolean( KEY_SUPPORTER_DISCORD, false );
	}

	public static String supporterThanksName() {
		return getString( KEY_THANKS_NAME, "", 64 );
	}

	public static void intro( boolean value ) {
		put( KEY_INTRO, value );
	}
	
	public static boolean intro() {
		return getBoolean( KEY_INTRO, true );
	}
	
	public static void lastClass( int value ) {
		put( KEY_LAST_CLASS, value );
	}
	
	public static int lastClass() {
		return getInt( KEY_LAST_CLASS, 0, 0, 3 );
	}
	
	public static void challenges( int value ) {
		put( KEY_CHALLENGES, value );
	}
	
	public static int challenges() {
		return getInt( KEY_CHALLENGES, 0, 0, Challenges.MAX_VALUE );
	}

	public static void customSeed( String value ){
		put( KEY_CUSTOM_SEED, value );
	}

	public static String customSeed() {
		return getString( KEY_CUSTOM_SEED, "", 20);
	}

	public static final String KEY_MP_NAME = "multiplayer_name";

	public static void multiplayerName( String value ){
		put( KEY_MP_NAME, value );
	}

	public static String multiplayerName() {
		return getString( KEY_MP_NAME, "", 20);
	}

	public static final String KEY_RELAY_CLIENT_ID = "relay_client_id";
	public static final String KEY_RELAY_HOST      = "relay_host";
	public static final String KEY_RELAY_DEV_TOKEN = "relay_dev_token";

	public static void relayClientId( String value ){
		put( KEY_RELAY_CLIENT_ID, value );
	}

	public static String relayClientId() {
		return getString( KEY_RELAY_CLIENT_ID, "", 32);
	}

	//empty means the shipped relay; set only to point a test build at another one
	public static void relayHost( String value ){
		put( KEY_RELAY_HOST, value );
	}

	public static String relayHost() {
		return getString( KEY_RELAY_HOST, "", 64);
	}

	//the relay's own test secret, typed in on the device that needs it. Empty here and
	//in every shipped copy: the secret lives on the relay, which can rotate it, and not
	//in the game, where it could be read out of the package and never taken back
	public static void relayDevToken( String value ){
		put( KEY_RELAY_DEV_TOKEN, value );
	}

	public static String relayDevToken() {
		return getString( KEY_RELAY_DEV_TOKEN, "", 128);
	}

	public static void lastDaily( long value ){
		put( KEY_LAST_DAILY, value );
	}

	public static long lastDaily() {
		return getLong( KEY_LAST_DAILY, 0);
	}

	public static void supportNagged( boolean value ) {
		put( KEY_SUPPORT_NAGGED, value );
	}

	public static boolean supportNagged() {
		return getBoolean(KEY_SUPPORT_NAGGED, false);
	}

	public static void victoryNagged( boolean value ) {
		put( KEY_VICTORY_NAGGED, value );
	}

	public static boolean victoryNagged() {
		return getBoolean(KEY_VICTORY_NAGGED, false);
	}

	public static void vaultInjureWarns( int value ) {
		put( KEY_VAULT_INJURE_WARNS, value );
	}

	public static int vaultInjureWarns() {
		return getInt(KEY_VAULT_INJURE_WARNS, 0);
	}

	//Input

	public static final String KEY_CONTROLLER_SENS  = "controller_sens";
	public static final String KEY_MOVE_SENS        = "move_sens";

	public static void controllerPointerSensitivity( int value ){
		put( KEY_CONTROLLER_SENS, value );
	}

	public static int controllerPointerSensitivity(){
		return getInt(KEY_CONTROLLER_SENS, 5, 1, 10);
	}

	public static void movementHoldSensitivity( int value ){
		put( KEY_MOVE_SENS, value );
	}

	public static int movementHoldSensitivity(){
		return getInt(KEY_MOVE_SENS, 3, 0, 4);
	}

	//Connectivity

	public static final String KEY_NEWS     = "news";
	public static final String KEY_UPDATES	= "updates";
	public static final String KEY_BETAS	= "betas";
	public static final String KEY_WIFI     = "wifi";

	public static final String KEY_NEWS_LAST_READ = "news_last_read";

	public static void news(boolean value){
		put(KEY_NEWS, value);
	}

	public static boolean newsDefault = true;

	public static boolean news(){
		return getBoolean(KEY_NEWS, newsDefault);
	}

	public static void updates(boolean value){
		put(KEY_UPDATES, value);
	}

	public static boolean updates(){
		return getBoolean(KEY_UPDATES, true);
	}

	public static void betas(boolean value){
		put(KEY_BETAS, value);
	}

	public static boolean betas(){
		return getBoolean(KEY_BETAS, Game.version.contains("BETA") || Game.version.contains("RC"));
	}

	public static void WiFi(boolean value){
		put(KEY_WIFI, value);
	}

	public static boolean WiFi(){
		return getBoolean(KEY_WIFI, true);
	}

	public static void newsLastRead(long lastRead){
		put(KEY_NEWS_LAST_READ, lastRead);
	}

	public static long newsLastRead(){
		return getLong(KEY_NEWS_LAST_READ, 0);
	}

	//Multiplayer

	public static final String KEY_MP_LAST_IP   = "mp_last_ip";
	public static final String KEY_MP_LAST_PORT = "mp_last_port";

	public static void lastMultiplayerIP(String value){
		put(KEY_MP_LAST_IP, value);
	}

	public static String lastMultiplayerIP(){
		return getString(KEY_MP_LAST_IP, "");
	}

	public static void lastMultiplayerPort(int value){
		put(KEY_MP_LAST_PORT, value);
	}

	public static int lastMultiplayerPort(){
		return getInt(KEY_MP_LAST_PORT, 5800);
	}

	//Audio
	
	public static final String KEY_MUSIC		= "music";
	public static final String KEY_MUSIC_VOL    = "music_vol";
	public static final String KEY_SOUND_FX		= "soundfx";
	public static final String KEY_SFX_VOL      = "sfx_vol";
	public static final String KEY_IGNORE_SILENT= "ignore_silent";
	public static final String KEY_MUSIC_BG     = "music_bg";
	public static final String KEY_AMBIENCE     = "ambience";
	public static final String KEY_AMBIENCE_VOL = "ambience_vol";
	public static final String KEY_SPATIAL      = "spatial_audio";
	public static final String KEY_ACOUSTICS    = "room_acoustics";
	public static final String KEY_SPATIAL_STRENGTH   = "spatial_strength";
	public static final String KEY_ACOUSTICS_STRENGTH = "acoustics_strength";

	public static void music( boolean value ) {
		Music.INSTANCE.enable( value );
		put( KEY_MUSIC, value );
	}
	
	public static boolean music() {
		return getBoolean( KEY_MUSIC, true );
	}
	
	public static void musicVol( int value ){
		Music.INSTANCE.volume(value*value/100f);
		put( KEY_MUSIC_VOL, value );
	}
	
	public static int musicVol(){
		return getInt( KEY_MUSIC_VOL, 10, 0, 10 );
	}
	
	public static void soundFx( boolean value ) {
		Sample.INSTANCE.enable( value );
		put( KEY_SOUND_FX, value );
	}
	
	public static boolean soundFx() {
		return getBoolean( KEY_SOUND_FX, true );
	}
	
	public static void SFXVol( int value ) {
		Sample.INSTANCE.volume(value*value/100f);
		put( KEY_SFX_VOL, value );
	}
	
	public static int SFXVol() {
		return getInt( KEY_SFX_VOL, 10, 0, 10 );
	}

	//the ambience channel: a place's background sounds (levels/ambience), apart from the effects
	public static void ambience( boolean value ) {
		Sample.INSTANCE.ambientEnable( value );
		put( KEY_AMBIENCE, value );
	}

	public static boolean ambience() {
		return getBoolean( KEY_AMBIENCE, true );
	}

	public static void ambienceVol( int value ) {
		Sample.INSTANCE.ambientVolume( value*value/100f );
		put( KEY_AMBIENCE_VOL, value );
	}

	public static int ambienceVol() {
		return getInt( KEY_AMBIENCE_VOL, 10, 0, 10 );
	}

	//spatial sound (audio.SpatialSound): every effect and the ambience panned harder to its side
	//and quieter further off; off, both sound as they always have
	public static void spatialAudio( boolean value ) {
		SpatialSound.on = value;
		put( KEY_SPATIAL, value );
	}

	public static boolean spatialAudio() {
		return getBoolean( KEY_SPATIAL, true );
	}

	//room acoustics (audio.RoomAcoustics): the effects with their room's reverb and echo, and dull
	//through doors and rock; off, they sound as they always have
	public static void roomAcoustics( boolean value ) {
		RoomAcoustics.enable( value );
		put( KEY_ACOUSTICS, value );
	}

	public static boolean roomAcoustics() {
		return getBoolean( KEY_ACOUSTICS, true );
	}

	//how strong each is, 1 to 5 (2 is how they first sounded)
	public static void spatialStrength( int value ) {
		SpatialSound.strength( value );
		put( KEY_SPATIAL_STRENGTH, SpatialSound.strength );
	}

	public static int spatialStrength() {
		return getInt( KEY_SPATIAL_STRENGTH, SpatialSound.DEFAULT_STRENGTH, SpatialSound.MIN_STRENGTH, SpatialSound.MAX_STRENGTH );
	}

	public static void acousticsStrength( int value ) {
		RoomAcoustics.strength( value );
		put( KEY_ACOUSTICS_STRENGTH, RoomAcoustics.strength );
	}

	public static int acousticsStrength() {
		return getInt( KEY_ACOUSTICS_STRENGTH, RoomAcoustics.DEFAULT_STRENGTH, RoomAcoustics.MIN_STRENGTH, RoomAcoustics.MAX_STRENGTH );
	}

	public static void ignoreSilentMode( boolean value ){
		put( KEY_IGNORE_SILENT, value);
		Game.platform.setHonorSilentSwitch(!value);
	}

	public static boolean ignoreSilentMode(){
		return getBoolean( KEY_IGNORE_SILENT, false);
	}

	public static void playMusicInBackground( boolean value ){
		put( KEY_MUSIC_BG, value);
	}

	public static boolean playMusicInBackground(){
		return getBoolean( KEY_MUSIC_BG, true);
	}
	
	//Languages
	
	public static final String KEY_LANG         = "language";
	
	public static void language(Languages lang) {
		put( KEY_LANG, lang.code());
	}
	
	//one update put every game back in English, once: the flag says it has been done, so a
	//language chosen after it stays
	public static final String KEY_LANG_RESET   = "language_reset_1";

	/** Back to English the first time a game with this update starts; true when it did. */
	public static boolean resetLanguageOnce() {
		if (getBoolean(KEY_LANG_RESET, false)) return false;
		put(KEY_LANG, Languages.ENGLISH.code());
		put(KEY_LANG_RESET, true);
		return true;
	}

	public static Languages language() {
		String code = getString(KEY_LANG, null);
		if (code == null){
			return Languages.matchLocale(Locale.getDefault());
		} else {
			return Languages.matchCode(code);
		}
	}

	//Day/Night cycle

	public static final String KEY_CLOCK_CYCLE = "clock_based_cycle";

	public static void clockBasedCycle( boolean value ) {
		put( KEY_CLOCK_CYCLE, value );
	}

	public static boolean clockBasedCycle() {
		return getBoolean( KEY_CLOCK_CYCLE, false );
	}

	//Window management (desktop only atm)
	
	public static final String KEY_WINDOW_WIDTH     = "window_width";
	public static final String KEY_WINDOW_HEIGHT    = "window_height";
	public static final String KEY_WINDOW_MAXIMIZED = "window_maximized";
	public static final String KEY_FULLSCREEN_MONITOR = "fullscreen_monitor";

	public static void windowResolution( Point p ){
		put(KEY_WINDOW_WIDTH, p.x);
		put(KEY_WINDOW_HEIGHT, p.y);
	}
	
	public static Point windowResolution(){
		return new Point(
				getInt( KEY_WINDOW_WIDTH, 800, 720, Integer.MAX_VALUE ),
				getInt( KEY_WINDOW_HEIGHT, 600, 400, Integer.MAX_VALUE )
		);
	}
	
	public static void windowMaximized( boolean value ){
		put( KEY_WINDOW_MAXIMIZED, value );
	}
	
	public static boolean windowMaximized(){
		return getBoolean( KEY_WINDOW_MAXIMIZED, false );
	}

	public static void fulLScreenMonitor( int value ){
		put( KEY_FULLSCREEN_MONITOR, value);
	}

	public static int fulLScreenMonitor(){
		return getInt( KEY_FULLSCREEN_MONITOR, 0 );
	}
}
