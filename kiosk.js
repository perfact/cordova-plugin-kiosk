
var exec = require('cordova/exec');

var KioskPlugin = {
    
    exitKiosk: function () {
        exec(function () {}, function (error) {
            alert("KioskPlugin.exitKiosk failed: " + error);
        }, "KioskPlugin", "exitKiosk", []);
    },
    
    isInKiosk: function (callback) {
        if(/ios|iphone|ipod|ipad/i.test(navigator.userAgent)) {
            callback(false); // ios not supported - cannot be in kiosk
            return;
        }
        exec(function (out) {
            callback(out == "true");
        }, function (error) {
            alert("KioskPlugin.isInKiosk failed: " + error);
        }, "KioskPlugin", "isInKiosk", []);
    },
    
    isSetAsLauncher: function (callback) {
        if(/ios|iphone|ipod|ipad/i.test(navigator.userAgent)) {
            callback(false); // ios not supported - cannot be in kiosk
            return;
        }
        exec(function (out) {
            callback(out == "true");
        }, function (error) {
            alert("KioskPlugin.isSetAsLauncher failed: " + error);
        }, "KioskPlugin", "isSetAsLauncher", []);
    },
    
    setAllowedKeys: function (keyCodes) {
        exec(function () {}, function (error) {
            alert("KioskPlugin.setAllowedKeys failed: " + error);
        }, "KioskPlugin", "setAllowedKeys", keyCodes);
    },

    // Enable or disable Android's Lock Task Mode (blocks the notification
    // shade, quick settings and recents). The setting is persisted and
    // re-applied on every start. The callback receives whether the app is in
    // lock task right now; a pinning dialog may still be open at that point.
    setLockTask: function (enabled, callback, errorCallback) {
        exec(function (out) {
            if (callback) callback(out == "true");
        }, errorCallback || function (error) {
            console.error("KioskPlugin.setLockTask failed: " + error);
        }, "KioskPlugin", "setLockTask", [!!enabled]);
    },

    // Leave Lock Task Mode until the app process ends, without changing the
    // persisted setting.
    unlockLockTask: function (callback, errorCallback) {
        exec(function (out) {
            if (callback) callback(out == "true");
        }, errorCallback || function (error) {
            console.error("KioskPlugin.unlockLockTask failed: " + error);
        }, "KioskPlugin", "unlockLockTask", []);
    },

    isInLockTask: function (callback) {
        exec(function (out) {
            callback(out == "true");
        }, function (error) {
            console.error("KioskPlugin.isInLockTask failed: " + error);
        }, "KioskPlugin", "isInLockTask", []);
    }
    
}

module.exports = KioskPlugin;

