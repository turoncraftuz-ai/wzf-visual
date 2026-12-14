WZF VISUAL — Minecraft Fabric 1.21.4 (Qishki Nashr)
====================================================

GITHUB ORQALI .JAR QILISH (KOMPYUTERSIZ HAM MUMKIN):
1. GitHub.com saytida yangi repository oching (masalan: wzf-visual).
2. Ushbu ZIP ichidagi BARCHA fayllarni (shu jumladan ".github" papkasini!) GitHub repository'ga yuklang (Upload files).
3. GitHub'da "Actions" bo'limiga kiring -> "Build WZF Visual JAR" ni tanlab "Run workflow" bosing (yoki push bo'lganda o'zi boshlanadi).
4. ~1-2 daqiqada build tugaydi va pastda "Artifacts -> wzf-visual-1.21.4-jar" chiqadi — yuklab oling!

KOMPYUTERDA BUILD QILISH (Gradle 8.12 + Java 21 bilan):
1. Terminalda ushbu papka ichida: gradle build
2. Tayyor .jar fayli build/libs/ papkasida chiqadi.
3. Uni .minecraft/mods/ papkasiga tashlang (Fabric Loader 1.21.4 + Fabric API bilan).
4. O'yin ichida "Right Shift" tugmasi bilan Qishki GUI'ni ochishingiz mumkin.
