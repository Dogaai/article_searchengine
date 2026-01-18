public class HashTable<K,V> implements HashMap<K,V>{
    HashEntry<K,V>[] table;
    private int capacity;
    private int size =0;
    private long collisionCount = 0;//for total probes count
    private double loadFactor;
    private CollisionMode collisionMode;
    private HashMode hashMode;

    public HashTable(int capacity, double loadFactor,CollisionMode collisionMode,HashMode hashMode) {
        this.capacity =capacity;
        this.loadFactor=loadFactor;
        this.hashMode=hashMode;
        this.collisionMode=collisionMode;

        this.table=new HashEntry[capacity];
        this.collisionCount=0;
    }

    //finds hash code summing ascıı values of all characters
    public int ssf(String key){
        int sum=0;
        for(int i=0;i<key.length();i++){
            char c=key.charAt(i);
            sum+=c;
        }
        return sum;
    }

    //polynomial accumlation function
    public int paf(String key){
        int z=33;//given in the assignment
        long hash=0;
        for(int i=0;i<key.length();i++){
            char c=Character.toLowerCase(key.charAt(i));
            int value=c-'a'+1;//alpahbet characters

        if(value>26||value<1){
            value=27;//not letter
        }
        hash=hash*z+value;//horners rule hash = hash*z + value
        }

        return (int)hash;

    }


    //hashcode for an index
    public int hashFunction(K Key){
        String s=Key.toString();
        int initial_hash=0;

        if(hashMode==HashMode.SSF){
            initial_hash=ssf(s);
        }
        if(hashMode==HashMode.PAF){//else bloğuna çevrilebilir
            initial_hash=paf(s);
        }

        return Math.abs(initial_hash)%capacity;
    }

    //collision
    public int linearProbing(K Key, int inital_index){

        for(int i=0;i<capacity;i++){
            int index=(inital_index+i)%capacity;//calcultaing the next empty index
            if(table[index]==null) return index;//is this slot is null,deleted?
            if(table[index].isDeleted()) return index;

            if(table[index].getKey().equals(Key)) return index;

            collisionCount++;

        }

        return -1;//table is full
    }

    //another collision
    private int doubleHash(K Key, int inital_index){

        //second function
        int h2= 7-(ssf(Key.toString())%7);
        if(h2==0) h2=1;//ensue it's not zero


        for(int i=0;i<capacity;i++){
            int index=(inital_index+i*h2)%capacity;//calculating index

            if(table[index]==null||table[index].isDeleted()) return index;

            if(table[index].getKey().equals(Key)) return index;//if key found

            collisionCount++;

        }

        return -1;//table is full
    }


    @Override
    public V put(K key, V value) {//insert
        if((double)size/capacity>= loadFactor){
            rehash();
        }

        int inital_index=hashFunction(key);

        int which_index;

        if(collisionMode==CollisionMode.LP)//finding final index by choosing the probing options
            which_index=linearProbing(key,inital_index);
        else
            which_index=doubleHash(key,inital_index);


        if(which_index==-1){
            return null;
        }

        V old_value=null;

        //insert new entry
        if(table[which_index]==null||table[which_index].isDeleted()){
            table[which_index]=new HashEntry<>(key,value);
            size++;
        }
        else{//or it exist uptade it
            old_value=table[which_index].getValue();
            table[which_index].setValue(value);
            table[which_index].setDeleted(false);
        }
        return old_value;
    }


    @Override
    public V remove(K key) {
        //test
        int initial_index= hashFunction(key);
        int index=initial_index;

        for(int i=0;i<capacity;i++){
            if (table[index]==null)   return null;

            //if key found, set "deleted"
            if(!table[index].isDeleted()&&table[index].getKey().equals(key)){
                V previous_value=table[index].getValue();
                table[index].setDeleted(true);
                size--;

                return previous_value;
            }

            //finding next index by collison mode
            if(collisionMode==CollisionMode.LP)
                index=(index+1)%capacity;
            else{
                int h2=7-(ssf(key.toString())%7);
                index=(index+h2)%capacity;
            }
        }

        return null;
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public int capacity(int hashCode) { return Math.abs(hashCode) % table.length; }


    @Override
    public long getCollisionCount() { return collisionCount; }

    @Override
    public void setLoadFactor(double loadFactor) { this.loadFactor = loadFactor; }

    @Override
    public V get(K key) {
        int initial_index =hashFunction(key);
        int index = initial_index;

        for(int i=0;i<capacity;i++){
            if(table[index]==null){
                return null;
            }
            //if key found
            if(!(table[index].isDeleted())&&table[index].getKey().equals(key)){
                return table[index].getValue();

            }
            //finding next index by collision mode
            if(collisionMode == CollisionMode.LP){
                index =(index+1)%capacity;

            }
            else{
                int h2 = 7 -(ssf(key.toString())%7);
                index = (index +h2) % capacity;
            }
        }
        return null;

    }
    private boolean isPrime(int n){
        if(n<=1){
            return false;
        }
        for(int i=2;i*i<=n;i++){
            if(n%i==0){
                return false;
            }
        }
        return true;
    }
    private int getNextPrime(int min){
        int n = min;
        while(true){
            if(isPrime(n)){
                return n;
            }
            n++;
        }
    }

    @Override
    public void rehash() {//resizing by capacity
        /*int previous_Capacity = capacity;
        HashEntry<K,V>[] previous_Table = table;
        capacity = capacity*2;//doubling capacity
        table = new HashEntry[capacity];//new table with new capacity
        size=0;
        collisionCount=0;

        //insert all old entries to new resized table
        for(int i=0;i<previous_Capacity;i++){
            if(previous_Table[i]!=null&&!previous_Table[i].isDeleted()){
                put(previous_Table[i].getKey(),previous_Table[i].getValue());
            }
        }*/
        int previous_Capacity = capacity;
        HashEntry<K,V>[] previous_Table = table;
        int new_capacity = capacity*2;
        if(collisionMode == CollisionMode.DH){
            new_capacity = getNextPrime(new_capacity);
        }
        capacity = new_capacity;
        table = new HashEntry[capacity];
        size=0;
        collisionCount=0;
        for(int i=0;i<previous_Capacity;i++){
            if(previous_Table[i] !=null &&!previous_Table[i].isDeleted()){
                put(previous_Table[i].getKey(),previous_Table[i].getValue());
            }
        }


    }



    public int getCapacity() {
        return capacity;
    }
}

