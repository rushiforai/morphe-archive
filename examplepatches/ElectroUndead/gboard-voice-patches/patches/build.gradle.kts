tasks.withType<Jar>().configureEach {
    archiveBaseName.set("gboard-voice-patches")
}

patches {
    about {
        name = "Gboard GigaAM-Dev & Cloud Voice"
        description = "Lightweight offline GigaAM-Dev (transcribe.cpp), cloud ASR (ElevenLabs, Deepgram, Groq), dynamic dictation modal with pause/resume, experimental live streaming dictation, and external offline YDIC dictionary for Gboard over GboardSamsung v4.26.0+"
        source = "https://github.com/ElectroUndead/gboard-voice-patches"
        author = "ElectroUndead"
        contact = "https://boosty.to/electroundead"
        website = "https://boosty.to/electroundead"
        license = "GPLv3"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}