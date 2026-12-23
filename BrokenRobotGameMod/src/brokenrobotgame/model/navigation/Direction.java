package brokenrobotgame.model.navigation;

/**
 * Direction - абстракция направления в системе координат "север-юг-восток-запад"; 
 * позволяет сравнивать направления и порождать новые направления относительно 
 * текущего
 */
public class Direction {

    /**
     * Направление - угол от 0 до 360 градусов
     */
    private int _angle = 90;

    /** Конструктор направления по углу
     *
     * @param angle - угол
     */
    private Direction(int angle) {
        // Приводим заданный угол к допустимому диапазону 
        angle = angle%360;
        if(angle < 0)    angle += 360;
        
        this._angle = angle;
    }
    
    // ------------------ Возможные направления ---------------------

    /**
     * Создание направления "Север"
     */
    public static Direction north()
    { return new Direction(90); }

    /**
     * Создание направления "Юг"
     */
    public static Direction south()
    { return new Direction(270); }

    /**
     * Создание направления "Восток"
     */
    public static Direction east()
    { return new Direction(0); }

    /**
     * Создание направления "Запад"
     */
    public static Direction west()
    { return new Direction(180); }
    
  
    // ------------------ Новые направления ---------------------

    /** Создание копии направления
     *
     * @return копия направления
     */
    @Override
    public Direction clone(){ 
        return new Direction(this._angle); 
    }

    /** Поворот по часовой стрелке на 90 градусом
     *
     * @return новое направление
     */
    public Direction clockwise() { 
        return new Direction(this._angle-90); 
    }

    /** Поворот против часовой стрелки на 90 градусов
     *
     * @return новое направление
     */
    public Direction anticlockwise() { 
        return new Direction(this._angle+90); 
    }

    /** Поворот на 180 градусов
     *
     * @return новое направление (противоположное)
     */
    public Direction opposite() { 
        return new Direction(this._angle+180); 
    }

    /** Поворот вправо (на 90 градусов)
     *
     * @return новое направление
     */
    public Direction rightword()  { 
        return clockwise(); 
    }

    /** Поворот влево (на 90 градусов)
     *
     * @return новое направление
     */
    public Direction leftword()  { 
        return anticlockwise(); 
    }
    
    // ------------------ Сравнить направления ---------------------

    /** Сравнение двух направлений
     *
     * @param other - второе направление (другой объект)
     * @return true - направления эквивалентны, false - нет
     */
    @Override
    public boolean equals(Object other) {

        if(other instanceof Direction) {
            // Типы совместимы, можно провести преобразование
            Direction otherDirect = (Direction)other;
            // Возвращаем результат сравнения углов
            return  _angle == otherDirect._angle;
        }
        
        return false;
    }

    /**
     * Хэш код направления
     */
    @Override
    public int hashCode() {
        return this._angle;
    }

    /** Являются ли направления противоположными
     *
     * @param other - второе направление
     * @return true - направления противоположны, false - нет
     */
    public boolean isOpposite(Direction other) {
        return this.opposite().equals(other);
    }
}