package main

import (
	"os"
	"os/exec"
	"path/filepath"
	"runtime"
)

func command(path, platform string) *exec.Cmd {
	home := filepath.Dir(path)
	bin := "runtime/Contents/Home/bin/java"
	if platform == "windows" {
		bin = "runtime/bin/javaw.exe"
	}
	return exec.Command(filepath.Join(home, bin), "-Dapple.awt.application.name=TallyFold", "-jar", filepath.Join(home, "TallyFold.jar"))
}

func main() {
	path, err := os.Executable()
	if err != nil || command(path, runtime.GOOS).Run() != nil {
		os.Exit(1)
	}
}
