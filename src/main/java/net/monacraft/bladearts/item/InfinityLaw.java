package net.monacraft.bladearts.item;

public enum InfinityLaw {
    SPACE("LAW OF SPACE", "空間法則：幻影剣射程・空間斬撃強化"),
    TIME("LAW OF TIME", "時間法則：敵行動遅延・遅延斬撃"),
    GRAVITY("LAW OF GRAVITY", "重力法則：敵の吸引・拘束"),
    ENERGY("LAW OF ENERGY", "動力法則：SA出力・連撃強化"),
    LIFE("LAW OF LIFE", "生命法則：体力回復・状態異常耐性"),
    VOID("LAW OF VOID", "虚無法則：防御貫通・虚無攻撃"),
    CAUSALITY("LAW OF CAUSALITY", "因果法則：過去斬撃の再発動"),
    INFINITY("LAW OF INFINITY", "無限法則：複数法則の同時発動");

    private final String code;
    private final String description;

    InfinityLaw(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String code() { return code; }
    public String description() { return description; }

    public InfinityLaw next() {
        InfinityLaw[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }
}
