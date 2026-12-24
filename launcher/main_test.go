package main

import (
	"os"
	"path/filepath"
	"reflect"
	"strings"
	"testing"
)

func TestCommand(t *testing.T) {
	dir := filepath.Join("Test Folder", "中文", "MacOS")
	for platform, runtime := range map[string]string{"windows": "runtime/bin/javaw.exe", "darwin": "runtime/Contents/Home/bin/java"} {
		cmd := command(filepath.Join(dir, "TallyFold"), platform)
		expected := []string{filepath.Join(dir, runtime), "-Dapple.awt.application.name=TallyFold", "-jar", filepath.Join(dir, "TallyFold.jar")}
		if !reflect.DeepEqual(cmd.Args, expected) {
			t.Fatal(cmd.Args)
		}
	}
}

func TestMacBundle(t *testing.T) {
	plist, err := os.ReadFile("../macos/Info.plist")
	if err != nil {
		t.Fatal(err)
	}
	for key, value := range map[string]string{"CFBundleExecutable": "TallyFold", "CFBundleIdentifier": "com.xinlym.tallyfold", "CFBundleShortVersionString": "1.0.0"} {
		if !strings.Contains(string(plist), "<key>"+key+"</key><string>"+value+"</string>") {
			t.Fatal(key)
		}
	}
}
