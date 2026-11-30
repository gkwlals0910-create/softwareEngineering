// 상태이상의 이름, 턴당 피해량, 지속 횟수. 수치는 임시 밸런스이다.
public enum StatusEffect
{
    NONE("없음", 0, 0),
    BLEED("출혈", 3, 2),
    POISON("중독", 4, 3),
    BURN("화상", 5, 2);

    private final String label;
    private final int damage;
    private final int duration;

    StatusEffect(String label, int damage, int duration)
    {
        this.label = label;
        this.damage = damage;
        this.duration = duration;
    }

    public String getLabel() { return label; }
    public int getDamage() { return damage; }
    public int getDuration() { return duration; }
}
