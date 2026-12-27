import tkinter as tk
from tkinter import messagebox
import os, sys, json, uuid, threading, subprocess, re, hashlib
from pathlib import Path
import minecraft_launcher_lib as ml
import shutil
ROOT = Path(os.environ.get("LOCALAPPDATA", str(Path.home()))) / "PulseLauncher"
ROOT.mkdir(parents=True, exist_ok=True)
GAME = ROOT / "game"
GAME.mkdir(exist_ok=True)
VERSION = "1.21.11"
SETTINGS = ROOT / "settings.json"
def bundle():
    return Path(getattr(sys, "_MEIPASS", Path(__file__).resolve().parent))
class App:
    def __init__(self):
        self.root=tk.Tk()
        self.root.title("Pulse Launcher")
        self.root.geometry("800x510")
        self.root.configure(bg="#101010")
        try: self.nick=tk.StringVar(value=json.loads(SETTINGS.read_text(encoding="utf-8")).get("nick","Player"))
        except Exception: self.nick=tk.StringVar(value="Player")
        self.status=tk.StringVar(value="Готов к запуску")
        self.busy=False
        self.canvas=tk.Canvas(self.root,bg="#101010",highlightthickness=0)
        self.canvas.pack(fill="both",expand=True)
        self.panel=tk.Frame(self.canvas,bg="#191919",padx=28,pady=22)
        self.canvas.create_window(36,36,window=self.panel,anchor="nw")
        tk.Label(self.panel,text="PULSE / LAUNCHER",font=("Segoe UI",25,"bold"),fg="white",bg="#191919").pack(anchor="w")
        tk.Label(self.panel,text="MINECRAFT JAVA  •  1.21.11",font=("Segoe UI",11),fg="#bdbdbd",bg="#191919").pack(anchor="w",pady=(4,24))
        tk.Label(self.panel,text="Оффлайн-никнейм",fg="white",bg="#191919").pack(anchor="w")
        tk.Entry(self.panel,textvariable=self.nick,font=("Segoe UI",14),bg="#303030",fg="white",insertbackground="white",relief="flat",width=28).pack(anchor="w",ipady=7,pady=8)
        self.play=tk.Button(self.panel,text="ИГРАТЬ",command=self.start,bg="white",fg="black",relief="flat",font=("Segoe UI",13,"bold"),width=20)
        self.play.pack(anchor="w",pady=12,ipady=5)
        tk.Label(self.panel,textvariable=self.status,wraplength=430,justify="left",fg="#cccccc",bg="#191919").pack(anchor="w")
        self.phase=0
        self.animate()
    def animate(self):
        import math
        self.canvas.delete("particle")
        w=max(1,self.canvas.winfo_width()); h=max(1,self.canvas.winfo_height())
        for i in range(32):
            x=(i*137+self.phase*(1+i%3))%w
            y=(i*79+int(15*math.sin(self.phase/35+i)))%h
            self.canvas.create_oval(x,y,x+2,y+2,fill="#777777",outline="",tags="particle")
        self.canvas.tag_lower("particle")
        self.phase+=1
        self.root.after(70,self.animate)
    def update(self,s): self.root.after(0,lambda:self.status.set(s))
    def start(self):
        if self.busy: return
        nick=self.nick.get().strip()
        if not re.fullmatch(r"[A-Za-z0-9_]{3,16}",nick):
            messagebox.showerror("Ник","Используй 3–16 латинских букв, цифр или _.")
            return
        java=bundle()/"runtime"/"bin"/"javaw.exe"
        if not java.exists():
            messagebox.showerror("Java","Нет встроенной Java.")
            return
        SETTINGS.write_text(json.dumps({"nick":nick}),encoding="utf-8")
        self.busy=True; self.play.configure(state="disabled")
        threading.Thread(target=self.launch,args=(nick,str(java)),daemon=True).start()
    def launch(self,nick,java):
        try:
            self.update("Загрузка файлов Minecraft…")
            ml.install.install_minecraft_version(VERSION,str(GAME))
            self.update("Установка Fabric и Pulse Visuals…")
            loader = "0.18.4"
            ml.fabric.install_fabric(VERSION,str(GAME),loader_version=loader)
            mods = GAME / "mods"
            mods.mkdir(exist_ok=True)
            for name in ("pulse-visuals.jar", "fabric-api.jar"):
                shutil.copy2(bundle() / "mods" / name, mods / name)
            profile = f"fabric-loader-{loader}-{VERSION}"
            uid=uuid.UUID(bytes=hashlib.md5(("OfflinePlayer:"+nick).encode("utf-8")).digest(),version=3)
            opts={"username":nick,"uuid":uid.hex,"token":"0","executablePath":java,"gameDirectory":str(GAME),"launcherName":"Pulse","launcherVersion":"1.0"}
            cmd=ml.command.get_minecraft_command(profile,str(GAME),opts)
            subprocess.Popen(cmd,cwd=str(GAME))
            self.update("Игра запущена.")
        except Exception as e: self.update("Ошибка: "+str(e))
        finally: self.root.after(0,lambda:(setattr(self,"busy",False),self.play.configure(state="normal")))
    def run(self): self.root.mainloop()
if __name__=="__main__": App().run()
