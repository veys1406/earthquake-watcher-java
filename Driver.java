package data_assignment2;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/*
*ONEMLI 
*Kullandığım classlar: ArrayList, DoublyLinkedList, LinkedQueue, List, Queue, SinglyLinkedList
*Error handling yapılmadı. Çalışması için dosyaların belirli bir formatta olması lazım.
*File pathler hardcode edildi, kullanıcıdan alınmıyor.
*DoublyLinkedList classına indexe gore işlem yapan get ve remove methodları ekledim sadece geri kalan hiçbir class ve methoda dokunmadım.
* (En alt satırlarda)


Bu classın amacı:
İki adet input dosyasını okumak (earthquake file ve watcher file) bu dosyalardan gelen bilgilere göre Earthquake ve Watcher
objelerini oluşturmak ve bu olayları zaman sırasına göre işleyerek gerekli mesajlartı yazdırmaktır.
*Aslında tek bir driver classında her şeyi yapabilirdim ama okunulabilirlik için Earthquake ve Watcher classı oluşturdum. Bunları tutan 
listeleri de aşağıda anlattım ayrı bi class olusturmadım listlerle.

Bu class instance variable olarak:
    - watcher list: Eklenen watcherları tutar
    - earthquake list: Son 6 saate ait depremleri tutar checkEarthquakes methoduyla
    - time: anlık zamanı tutar
        * Zaman her olay oldugunda o olayın zamanı olarak güncellenir yani birer birer artmaz.

Bu değişkenleri başka classlarda kullanmak için değil, sadece bu class içindeki static methodlardan erişebilmek için static instance
variable olarak tuttum.

Earthquake için olan linked list sadece son 6 saatin deprem bilgilerini(id saat yer enlem boylam derinlik şiddet) tutar. Watcher için
olan linked list ise Watcher objelerini (isim, enlem, boylam) tutar.

Kullandığım methodlar ve amaçları:
- main:
    İki dosyayı da okur, deprem ve watcher eventlerini queueya geçici olarak ekler. Hangi olay onceyse onu yapar ve zamanı gunceller
    Süresi dolmuş (6 saatten eski) depremleri kontrol eder.

- doWatcherAction(String[] array):
    Watcher filedan okunan actionları uygular. 3 farklı action vardır:
        add: Yeni bir watcher objesi oluşturur ve watcher_list’e ekler.Bu bilgiyi yazdırır.
        delete: Silinmesi istenen watcheri bulup siler.Bu bilgiyi yazdırır.
        query-largest: Son 6 saat içindeki en büyük depremi bulup yazdırır.

- doEarthquakeAction(ArrayList<String> array):
    Earthquake fileından okunan deprem bilgileriyle bir Earthquake objesi oluşturur ve earthquake_list e ekler.
    Her bir deprem eklendikten sonra watcher_listi dolaşır ve her watcher için depremle arasındaki mesafe hesaplanır ve bu mesafe
    2 * magnitude³ dan küçükse o watcherın depreme yakın olduğu yazdırılır.

- checkEarthquakes():
    earthquake_listin başındaki(en eski) depremleri kontrol eder. Eğer o deprem anlık zamandan 6 saatten önceyse listeden silinir.
*/
public class Driver {
    
    // Static yaptım çünkü tüm classtan erişilebilmesi lazım
    static DoublyLinkedList<Watcher> watcher_list; // watcher’ları tutan doubly linked list
    static DoublyLinkedList<Earthquake> earthquake_list; // Son 6 saatteki depremleri tutan doubly linked list.
    static int time=0;//Anlık zamanı tutar

    /*
    Bu main method dosyaları okur ama okudugu dosyalardaki actionları hemen işlemez önce linked queue'ya atar ilgili verileriyle sonrasında 
    bu queuedaki işlemler dequeuelanarak uytgun işlem yapılır.
    */
    public static void main(String[] args) {
        File earthquake_file = new File("2-earthquake-file");// Deprem dosyasını tutan file objesi
        File watcher_file = new File("2-watcher-file");// Watcher dosyasını tutan file objesi. 
        //                          (Bunları bilerek boyle yaptım cunku deprem fileı bittiğinde hemen watcherfile ı okuyabileyim )

        Queue<ArrayList<String>> temp_earthquake = new LinkedQueue<>();// Deprem dosyasının içeriğini geçici olarak tutan linked queue
        Queue<String[]> temp_watcher = new LinkedQueue<>();// Deprem dosyasının içeriğini geçici olarak tutan linked queue
        //(Bir depremin bilgileri 5 satıra dağıldığı için teker teker once bi arraye eklemek sonra queueya enqueuelamak lazım o yuzden
        // ArrayList kullandım .add methodu işimi kolaylaştıtıyor cunku. ama Watcherı tek bi satırda verdiği için string arrayi kullanabildim)
        
        watcher_list = new DoublyLinkedList<>();// Asıl eklenecek watcherların bilgisini tutacak listi initialize eder.
        earthquake_list = new DoublyLinkedList<>();// Asıl eklenecek depremlerin bilgisini tutacak listi initialize eder.
        try {//try bloğunun içinde bi exception fırlatılırsa program hata vermeden uygun mesajı yazdırsın diye 
            Scanner myReader = new Scanner(earthquake_file);// Deprem dosyasını okumak için Scanner objesi oluşturur.
            ArrayList<String> willBeInserted = new ArrayList<>(); // Earthquake linkedqueue ya eklenecek arraylist objesi.
            while(myReader.hasNext()){// Deprem dosyasının satırı bitene kadar tekrar eden while loopu 
                String line = myReader.nextLine();// Deprem dosyanın sonraki satırını tutar.
                if(line.equals("</earthquake>")){// Eğer okuduğu satır </earthquake> ise onceki depreme ait bilgilerin bitmiş demektir.
                    //Arraylist classının copy constructorı olmadığıdından yeni bi arraylist oluşturup ona atıyor tüm verileri
                    ArrayList<String> copy = new ArrayList<>();// Yeni bi arraylist oluşturdum çünkü diğer listi eklersek queueya 
                    // daha sonra clearladıgımda queuedaki list de clearlanır
                    for(String x : willBeInserted){// Kopyalayacagımız arraylistin tüm elemanlarını döner ve
                        copy.add(copy.size(),x);//Copy arrayine ekler bu elemanları
                    }
                    temp_earthquake.enqueue(copy);// En son bu copy arrayi queue ya ekler.
                }
                else if(line.equals("<earthquake>")){// Eğer okuduğumuz satır <earthquake> ise yeni deprem bilgileri geliyo demektir.
                    while(willBeInserted.size()!=0){// 
                        willBeInserted.remove(0);// Sürekli 0. indexi silerek tüm arrayi clearlar
                    }
                }
                else if(line.contains("<coordinates>")){// Coordinatı enlem boylam ve derinlik olarak tutmak istediğim için coordinat
                    //                                     lineını ozel bi if blogu içinde aldım.
                    line = line.replace("\t<coordinates> ","");// Bu satırın başındaki boşluğu ve coordinat yazılarını siler
                    line = line.replace(" </coordinates>","");// substring kullanmak istemediğim için replace methodunu kullandım
                    for(String x : line.split(", ")){// Geri kalan enlem boylam ve derinlik bilgilerini , lerden ayırarak yeni bi string 
                        willBeInserted.add(willBeInserted.size(), x);//arrayine atar ve bu bilgileri queue ya eklenecek arrayliste ekler
                    }
                }
                else{// Üstteki durumların herhangi biri oluşmadıysa deprem bilgilerini içeriyordur bu satır;
                    // Her satırda aşağıdaki Stringleri içeren her şeyi siler.(Biliyorum çok verimli bi yontem değil ama verimililik
                    // şimdilik önemli olmadığı ve okunulabilirliği iyi olmasını istediğim için bu şekilde yaptım)
                    String[] willBeDeleted = {"\t","<id> "," </id>","<time> "," </time>","<place> "," </place>","<coordinates> "," </coordinates>","<magnitude> "," </magnitude>"};
                    for(String x : willBeDeleted){// Üstteki stringlerin her birini temizler satırımızdan
                        line = line.replace(x,"");
                    }
                    willBeInserted.add(willBeInserted.size(), line); //En sonda kalan bilgileri queue ya eklenecek arrayliste ekler
                }
            }// Deprem dosyasını okuması bitti sıra Watcher fileında 
            myReader = new Scanner(watcher_file);// Scanner objesini watcher filei olarak değiştirir.
            while(myReader.hasNext()){// Watcher dosyasının satırı bitene kadar tekrar eden while loopu
                String line = myReader.nextLine();// Watcher dosyanın sonraki satırına geçer.
                temp_watcher.enqueue(line.split(" "));// Watcher dosyasında her satırda bir işlem oldugu için boşluklarından ayırarak
                //                                       işlemleri tutan queue ya ekler.
            }//Dosya okuma bitti
            int earthquake_time=0;//Depremin zamanıyla watcherin zamanını karşılaştırmak için ve timei güncellemek için initilize eder.
            int watcher_time=0;//Depremin zamanıyla watcherin zamanını karşılaştırmak için ve timei güncellemek için initilize eder.
            while(temp_earthquake.first()!=null && temp_watcher.first()!=null){//İkisini karşılaştırması için ikisinin de null olmaması
                //yani biri diğerinden once bitebilir bu durumda karşılaştıracagı bir şey olmadığı için altta if bloklarıyla hallettim o durumları
                //Deprem dosyasını okuyup eklediğimiz queueya eklenen ilk satırın (ilk deprem) zamanını int e çevirip günceller. 
                earthquake_time = Integer.parseInt(temp_earthquake.first().get(1));
                //Watcher dosyasını okuyup eklediğimiz queueya eklenen ilk satırın (ilk watcher actionu) zamanını int e çevirip günceller. 
                watcher_time = Integer.parseInt(temp_watcher.first()[0]);
                if(earthquake_time<watcher_time){//Watcherin zamanı depremden büyükse(Deprem daha önce eklenmeli)
                    time = earthquake_time;// Zamanı depremin olduğu zaman olarak günceller.
                    doEarthquakeAction(temp_earthquake.dequeue());//Depremi asıl deprem listesine ekleyen methoda şuanki depremin bilgilerini verir.
                }else if(watcher_time<earthquake_time){//Depremin zamanı watcherdan büyükse(Watcher işlemi daha önce yapılmalı)
                    time = watcher_time;// Zamanı watcher işlemi yapıldığı zaman olarak günceller.
                    doWatcherAction(temp_watcher.dequeue());//Watcher actionlarını uygulayan methoda şuanki watcher actionın bilgilerini verir.
                }else{// İkisinin zamanları birbirinden büyük değilse eşit demektir bu durumda iki oalyı da uygular
                    time = earthquake_time;// Zamanı depremin zamanı olarak gunceller.(Watcherinki de olabilirdi ikisi de aynı sonuçta)
                    // Zamanlar eşitse önce watcher, sonra deprem işlenir
                    doWatcherAction(temp_watcher.dequeue());//Watcher actionlarını uygulayan methoda şuanki watcher actionın bilgilerini verir.
                    doEarthquakeAction(temp_earthquake.dequeue());//Depremi asıl deprem listesine ekleyen methoda şuanki depremin bilgilerini verir.
                }
                //Deprem listesi sadece son 6 saatteki depremleri tutacağı için işlem ne olursa olsun depremleri kontrol eden method çalışır.
                checkEarthquakes();
            }
            if(temp_earthquake.first()==null){//Deprem filei bitmiş geriye watcher işlemleri kalmış demektir
                while(temp_watcher.size()!=0){//Watcher filei bitene kadar dönen loop
                    //Watcher dosyasını okuyup eklediğimiz queueya eklenen ilk satırın (ilk watcher actionu) zamanını int e çevirip günceller.
                    time = Integer.parseInt(temp_watcher.first()[0]);
                    doWatcherAction(temp_watcher.dequeue());//Watcher actionlarını uygulayan methoda şuanki watcher actionın bilgilerini verir.
                    //Deprem listesi sadece son 6 saatteki depremleri tutacağı için işlem ne olursa olsun depremleri kontrol eden method çalışır.
                    checkEarthquakes();
                }
            }
            else{//Üstteki durum sağlanmıyosa watcher filei bitmiş geriye derem filei kalmış demektir
                while(temp_earthquake.size()!=0){//Deprem filei bitene kadar dönen loop
                    //Deprem dosyasını okuyup eklediğimiz queueya eklenen ilk satırın (ilk deprem) zamanını int e çevirip günceller. 
                    time = Integer.parseInt(temp_earthquake.first().get(1));
                    //Depremi asıl deprem listesine ekleyen methoda şuanki depremin bilgilerini verir.
                    doEarthquakeAction(temp_earthquake.dequeue());
                    //Deprem listesi sadece son 6 saatteki depremleri tutacağı için işlem ne olursa olsun depremleri kontrol eden method çalışır.
                    checkEarthquakes();
                }
            }
        } catch (FileNotFoundException e) {// Filei bulamazsa fırlatılan exceptionu yakalar ve uygun mesajı yazdırır 
            System.out.println("File not found!");
        }
    }
    //Watcher filedan okunan actionları uygular.Parametre oalrak string arrayi alır(Watcher actionun bilgileri)
    public static void doWatcherAction(String[] array){
        if(array[1].equals("add")){// action typeı add ise 
            //Yeni bi watcher objesi oluşturur verilen bilgileri uygun türe dönüştürerek.
            Watcher temp = new Watcher(array[4],Double.parseDouble(array[2]),Double.parseDouble(array[3]));
            watcher_list.addLast(temp);// Üstte oluşturduğumuz watcher objesini watcher listesinin sonuna ekler.
            System.out.println(temp.getName()+" is added to the watcher-list\n");// Watcher eklendiği bilgisini yazdırır.
        }else if(array[1].equals("delete")){// action typeı delete ise 
            for(int i=0;i<watcher_list.size();i++){// listenin her elemanını dolaşır
                //(Get methodunu burada kullanmak için ekledim doublylinkedlist classına)
                if(watcher_list.get(i).getName().equals(array[2])){// Eğer watcher objesinin ismi silmek istediğimiz isimle aynıysa siler
                // remove methodunu burda kullanmak için yazdım dll classına(RemoveFirst ile de yapılabilir ama okunulabilir olsun diye boyle yaptım)
                    System.out.println(watcher_list.remove(i).getName()+" is removed from the watcher-list\n");// Silindiğin bilgisini yazdırır.
                }// İsmi bulamadığı durumu ele almadım error handlinge gireceği için.
            }
        }else if(array[1].equals("query-largest")){// action typeı query-largest ise
            checkEarthquakes();// saat güncelleneceği için ilk depremleri kontrol eder son 6 saatten eski deprem kalmaması için
            if(!earthquake_list.isEmpty()){// Deprem listesini dolaşır
                int maxIndex=0;// ilk önce en büyük depremin indexini 0 olarak ayarladım 
                for(int i=1;i<earthquake_list.size();i++){//1 den başlayarak listenin sonuna gider
                    //Bubble sort mantığı gibi sağdaki depremin şiddeti soldaki depreminkinden büyükse maxindexi günceller.
                    if(earthquake_list.get(i).getMagnitude() > earthquake_list.get(maxIndex).getMagnitude()) maxIndex=i;
                }
                //En şiddetli depremin bilgisini yazdırır.
                System.out.println("Largest earthquake in the past 6 hours:\n" +
                "Magnitude "+earthquake_list.get(maxIndex).getMagnitude()+" at "+earthquake_list.get(maxIndex).getPlace()+"\n");
            }else{// Deprem listesi boşsa( Hiçbir deprem eklenmemiş )
                System.out.println("No record on list\n");//Listenin boş oldugu bilgisini yazdırır.
            }
        }
    }
    /*Earthquake fileından okunan deprem bilgileriyle bir Earthquake objesi oluşturur ve earthquake_list e ekler.
    Her bir deprem eklendikten sonra watcher_listi dolaşır ve her watcher için depremle arasındaki mesafe hesaplanır ve bu mesafe
    2 * magnitude³ dan küçükse o watcherın depreme yakın olduğu yazdırılır. Parametre olarak ArrayList alır(Depremin bilgisi)
    */
    public static void doEarthquakeAction(ArrayList<String> array){
        // Verilen deprem bilgileriyle Earthquake objesi oluşturur uygun bilgileri uygun türe dönüştürerek
        //(Coordinatı enlem boylam ve derinlik olarak ayrı ayrı tuttum)
        Earthquake temp = new Earthquake(Integer.parseInt(array.get(0)),Integer.parseInt(array.get(1)),
                                        array.get(2),Double.parseDouble(array.get(3)),Double.parseDouble(array.get(4)),
                                        Double.parseDouble(array.get(5)),Double.parseDouble(array.get(6)));
        earthquake_list.addLast(temp);// Bu oluştururlan deprem objesini deprem listesine ekler.
        System.out.println("Earthquake "+temp.getPlace()+ " is inserted into the earthquake-list");// Depremin olduğu bilgisini yazdırır
        for(int i=0;i<watcher_list.size();i++){//Depreme yakın olup olmadığına bakmak için tüm watcherları dolaşır.
            double dist_lat=watcher_list.get(i).getLatitude()-Double.parseDouble(array.get(3));// Watcherin depreme enlem olarak uzaklığı
            double dist_lon=watcher_list.get(i).getLongitude()-Double.parseDouble(array.get(4));// Watcherin depreme boylam olarak uzaklığı
            //enlem uzaklığının karesiyle boylam uzunluğunun karesinin toplamının karekoku(iki nokta arası uzaklık) formulden kücükse(Depreme yakın)
            if(Math.sqrt((Math.pow(dist_lat,2))+(Math.pow(dist_lon,2))) < 2*(Math.pow(Double.parseDouble(array.get(6)),3))){
                System.out.println("Earthquake "+temp.getPlace()+ " is close to "+watcher_list.get(i).getName());// O watcherin deperem yakın oldugu bilgisini yazdırır.
            }
        }
        System.out.println();
    }
    //earthquake_listin başındaki(en eski) depremleri kontrol eder. Eğer o deprem anlık zamandan 6 saatten önceyse listeden silinir.Parametre almaz.
    public static void checkEarthquakes(){
        //liste boş değilse ve ilk eklenen deprem(en eski)in zamanı şuanki zamanın 6 eksiğinden küçükse (6 saatten eski) 
        //Sürekli 0. indexe bakıyoruz çünkü silinirse sağdakiler shiftlenir.
        while (!earthquake_list.isEmpty() && earthquake_list.get(0).getTime() < time - 6) {
            earthquake_list.remove(0);//O depremi listeden siler.
        }
    }
}