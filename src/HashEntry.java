public class HashEntry<K,V> {
    private K key;
    private V value;
    boolean isDeleted;

    HashEntry(K key,V value) {
        this.key = key;
        this.value = value;
        this.isDeleted=false;
    }

    public K getKey(){
        return key;
    }
    public V getValue(){
        return value;
    }
    public void setValue(V value){
        this.value=value;
    }
    public boolean isDeleted(){
        return isDeleted;
    }
    public void setDeleted(boolean del){
        this.isDeleted=del;
    }




}
