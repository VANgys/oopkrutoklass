package brokenrobotgame.model.navigation;

/**
 * Позиция на стыке двух ячеек
 */
public class MiddlePosition
{
    // ---------------------------------------------------------------------
    /* Определяем как позицию ячейки и направление от нее. 
     В нормализованном виде используются только направления "запад" и "север", 
     кроме крайних позиций справа и снизу поля */
    // ---------------------------------------------------------------------

    /**
     * Позиция клетки
     */
    private CellPosition _cellPosition;

    /**
     * Направление, в котором находится позиция на стыке ячеек
     */
    private Direction _direction;

    /**
     * Получить направление, в котором находится позиция на стыке ячеек
     */
    public Direction direction(){
        return _direction;
    }

    /**
     * Получить позицию клетки
     */
    public CellPosition cellPosition(){
        return _cellPosition;
    }
    
    // ------------------ Порождение "средних" позиций ---------------------

    /** Конструктор позиции на стыке двух ячеек
     *
     * @param cellPos - позиция клетки
     * @param direct - направление
     */
    public MiddlePosition(CellPosition cellPos, Direction direct){
        if(!cellPos.isValid())
        {
            throw new IllegalArgumentException("Некорректная позиция клетки");
        }    
        
        _cellPosition = cellPos;
        _direction = direct;
                
        normalize();
    }

    /**
     * Нормализовать позицию на стыке ячеек
     */
    private void normalize() {
       
        // По возможности приводим к направлению "север"
        if(_direction.equals(Direction.south()) && _cellPosition.hasNext(_direction))
        {
            _cellPosition = _cellPosition.next(_direction);
            _direction = Direction.north();
        }
        
        // Приводим к направлению "запад"
        if(_direction.equals(Direction.east()) && _cellPosition.hasNext(_direction))
        {
            _cellPosition = _cellPosition.next(_direction);
            _direction = Direction.west();
        }
    }

    /** Создание копии позиции на стыке ячеек
     *
     * @return созданная копия
     */
    @Override
    public MiddlePosition clone(){ 
        return new MiddlePosition(_cellPosition, _direction); 
    }

    /** Создание позиции на следующем стыке ячеек
     *
     * @param direct - направление
     * @return новая позиция
     */
    public MiddlePosition next(Direction direct) {
        // В заданном направлении имеется ячейка
        if(_cellPosition.hasNext(direct)) {
            return new MiddlePosition(_cellPosition.next(direct), _direction);
        }

        // В заданном направлении нет ячейки, но у крайней ячейки имеется вторая "средняя" позиция
        if(_direction.isOpposite(direct)) {
            return  new MiddlePosition(_cellPosition, _direction.opposite());
        }

        return null;
        //throw new IllegalArgumentException("Невозможно создать новую позицию");
    }

    /** Имеется ли позиция на стыке в заданном направлении
     *
     * @param direct направление
     * @return true - имеется, false - нет
     */
    public boolean hasNext(Direction direct){
        return _cellPosition.hasNext(direct) || _direction.isOpposite(direct);
    }


    // ------------------ Порождение позиций ячеек ---------------------

    /** Порождение позиции ячейки
     *
     * @param direct - направление
     * @return позиция ячейки
     */
    public CellPosition cellPosition(Direction direct){
        // Уже находимся в ячейке
        if(_direction.isOpposite(direct))
        {
            return _cellPosition.clone();
        }

        // Необходимо получить другую ячейку
        if(_direction.equals(direct) && _cellPosition.hasNext(direct))
        {
            return _cellPosition.next(direct);
        }

        throw new IllegalArgumentException("Нет ячейки в заданном направлении");
    }

    /** Имеется ли позиция в заданном направлении
     *
     * @param direct - направление
     * @return true - имеется, false - нет
     */
    public boolean hasCellPosition(Direction direct){
        return _direction.isOpposite(direct) || _cellPosition.hasNext(direct);
    }
        
    // ------------------ Сравнение позиций ---------------------

    /** Сравнение двух позиций на стыке клеток
     *
     * @param other вторая позиция (другой объект)
     * @return true - эквивалентны, false - нет
     */
    @Override
    public boolean equals(Object other){
        
        if(other instanceof MiddlePosition) {
            // Типы совместимы, можно провести преобразование
            MiddlePosition otherPosition = (MiddlePosition)other;
            
            // Описание позиций совпадает
            return _cellPosition.equals(otherPosition._cellPosition) && _direction.equals(otherPosition._direction);
        }
        
        return false;
    }

    /**
     * Хэш код позиции на стыке клеток
     */
    @Override
    public int hashCode(){
        return _direction.hashCode()*_cellPosition.hashCode();
    }
}