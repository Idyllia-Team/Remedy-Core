1. Зелье ночного зрения гаснет постепенно а не мигает

2. Автопрыжок

3. Анимация блоков

4. DELETE CLIENT CONFIG

5. Аддон для MacOS мышка чтобы в меню для этого была кнопка
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Redirect(
            method = "onPress",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/Minecraft;ON_OSX:Z",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private boolean disableControlLeftClickAsRightClick() {
        return false;
    }
}

6. Сделать так чтобы ванильные частицы от зелий не спавнились от 1 лица

7. Новый экран создания и захода в мир

8. OpenGL сделать как мод чисто для шейдеров
   - https://www.curseforge.com/minecraft/mc-mods/gla
   - https://www.curseforge.com/minecraft/mc-mods/slipstream