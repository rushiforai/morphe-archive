// Switches the player's character to the gender chosen in Morphe, once, after the save has loaded.
// Replaces duDebugDrawTileCacheContours, an unused debug routine.
typedef struct { _Alignas(16) char b[0x100]; } Customization;   // larger than Bpc::AvatarCustomization (0xd8)
typedef unsigned char Str[24];                                   // libc++ std::string, short form
#define H __attribute__((visibility("hidden")))
extern H void setQuidditchCustoms(void *avatar, const void *id);
extern H void setActor(void *avatar, const void *actor);
extern H Customization randomCustomization(int female, int style, long tag, const void *name);
extern H void setCustomization(void *avatar, const Customization *c);
extern H void destroyCustomization(Customization *c);
extern H void ***const ACTORS;                                   // Bpc::HPActorInfoFactory, already in use at this point

// Last four bytes of the compiled code. The patch overwrites them: 1 female, 0 male.
extern H const volatile int FEMALE;
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl FEMALE\n.hidden FEMALE\nFEMALE: .long 0x55aa55aa\n.text\n");

static const Str IDS[2] = {"\x24" "c_avatar_male_base", "\x28" "c_avatar_female_base"};   // same ids as AvatarGenderPickerVC

// Replaces the setQuidditchCustoms call of HPAvatar::onPlayerLoaded.
__attribute__((used, section(".text.a"))) void loaded(void **avatar, const void *id) {
    const char *actor = *avatar;                                 // null until a new player has chosen
    int female = FEMALE;
    if (actor && actor[0x38] != female) {
        void **factory = (void **)ACTORS;
        const char *target = ((const void *(*)(void *, const void *))(*(void ***)factory)[7])(factory, IDS[female]);
        if (target && target[0x38] == female) {
            // What AvatarGenderPickerVC does: the actor, then a starter look for it.
            Str name = {0};
            setActor(avatar, target);
            Customization c = randomCustomization(female, 1, 0, name);
            setCustomization(avatar, &c);
            destroyCustomization(&c);
        }
    }
    setQuidditchCustoms(avatar, id);
}
