#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>

#define SRAM_SIZE (64 * 1024) // 64KB Flash/SRAM for GBA (e.g. Advance Wars 2)

// Save state / SRAM management conforming to standard GBA .sav format
typedef struct {
    unsigned char data[SRAM_SIZE];
    char filepath[512];
    int dirty;
} GbaSaveManager;

static GbaSaveManager g_save_mgr;

void gba_save_init(const char *rom_path) {
    memset(&g_save_mgr, 0, sizeof(g_save_mgr));
    
    // Construct .sav filename from ROM path (e.g., game.gba -> game.sav)
    snprintf(g_save_mgr.filepath, sizeof(g_save_mgr.filepath), "%s", rom_path);
    char *ext = strrchr(g_save_mgr.filepath, '.');
    if (ext) {
        strcpy(ext, ".sav");
    } else {
        strcat(g_save_mgr.filepath, ".sav");
    }

    // Try loading existing .sav (compatible with VBA, mGBA, etc.)
    FILE *f = fopen(g_save_mgr.filepath, "rb");
    if (f) {
        fseek(f, 0, SEEK_END);
        long size = ftell(f);
        fseek(f, 0, SEEK_SET);
        if (size > 0) {
            long read_size = size < SRAM_SIZE ? size : SRAM_SIZE;
            fread(g_save_mgr.data, 1, read_size);
            printf("[SaveManager] Loaded standard GBA save: %s (%ld bytes)\n", g_save_mgr.filepath, read_size);
        }
        fclose(f);
    } else {
        printf("[SaveManager] No existing save found at %s, initialized blank SRAM.\n", g_save_mgr.filepath);
    }
}

unsigned char gba_sram_read(unsigned int offset) {
    if (offset < SRAM_SIZE) {
        return g_save_mgr.data[offset];
    }
    return 0xFF;
}

void gba_sram_write(unsigned int offset, unsigned char val) {
    if (offset < SRAM_SIZE) {
        if (g_save_mgr.data[offset] != val) {
            g_save_mgr.data[offset] = val;
            g_save_mgr.dirty = 1;
        }
    }
}

void gba_save_flush() {
    if (!g_save_mgr.dirty) return;
    
    FILE *f = fopen(g_save_mgr.filepath, "wb");
    if (f) {
        fwrite(g_save_mgr.data, 1, SRAM_SIZE, f);
        fclose(f);
        g_save_mgr.dirty = 0;
        printf("[SaveManager] Flushed standard .sav data to %s\n", g_save_mgr.filepath);
    }
}
