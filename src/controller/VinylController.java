package controller;

import java.util.ArrayList;
import java.util.Stack;
import model.Vinyl;

public class VinylController {

    public ArrayList<Vinyl> vinylList = new ArrayList<>();
    public Stack<Vinyl> deletedStack = new Stack<>();

    /* ================= CRUD ================= */

    // CREATE
    public boolean addVinyl(Vinyl v) {
        for (Vinyl x : vinylList) {
            if (x.id.equals(v.id)) {
                return false; // duplicate
            }
        }
        vinylList.add(v);
        return true;
    }

    // UPDATE (Linear Search)
    public boolean updateVinyl(Vinyl v) {
        for (int i = 0; i < vinylList.size(); i++) {
            if (vinylList.get(i).id.equals(v.id)) {
                vinylList.set(i, v);
                return true;
            }
        }
        return false;
    }

    // DELETE
    public boolean deleteVinyl(String id) {
        for (int i = 0; i < vinylList.size(); i++) {
            if (vinylList.get(i).id.equals(id)) {
                deletedStack.push(vinylList.get(i));
                vinylList.remove(i);
                return true;
            }
        }
        return false;
    }

    // UNDO DELETE (STACK)
    public void undoDelete() {
        if (!deletedStack.isEmpty()) {
            vinylList.add(deletedStack.pop());
        }
    }

    /* ================= SEARCH ================= */

    // LINEAR SEARCH
    public Vinyl linearSearch(String id) {
        for (Vinyl v : vinylList) {
            if (v.id.equals(id)) {
                return v;
            }
        }
        return null;
    }

    // reduce stock by quantity; returns true if successful
    public boolean reduceStock(String id, int qty) {
        for (int i = 0; i < vinylList.size(); i++) {
            Vinyl v = vinylList.get(i);
            if (v.id.equals(id)) {
                if (v.stock >= qty) {
                    v.stock -= qty;
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    public Vinyl getById(String id) {
        return linearSearch(id);
    }

    // BINARY SEARCH (must be sorted by ID)
    public Vinyl binarySearch(String id) {
        int low = 0;
        int high = vinylList.size() - 1;

        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = vinylList.get(mid).id.compareTo(id);

            if (cmp == 0) return vinylList.get(mid);
            if (cmp < 0) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }

    /* ================= SORTING ================= */

    // INSERTION SORT (Price)
    public void insertionSortByPrice() {
        for (int i = 1; i < vinylList.size(); i++) {
            Vinyl key = vinylList.get(i);
            int j = i - 1;
            while (j >= 0 && vinylList.get(j).price > key.price) {
                vinylList.set(j + 1, vinylList.get(j));
                j--;
            }
            vinylList.set(j + 1, key);
        }
    }

    // SELECTION SORT (Year)
    public void selectionSortByYear() {
        for (int i = 0; i < vinylList.size(); i++) {
            int min = i;
            for (int j = i + 1; j < vinylList.size(); j++) {
                if (vinylList.get(j).year < vinylList.get(min).year) {
                    min = j;
                }
            }
            Vinyl temp = vinylList.get(min);
            vinylList.set(min, vinylList.get(i));
            vinylList.set(i, temp);
        }
    }

    // MERGE SORT (Title)
    public void mergeSortByTitle() {
        vinylList = mergeSort(vinylList);
    }

    private ArrayList<Vinyl> mergeSort(ArrayList<Vinyl> list) {
        if (list.size() <= 1) return list;

        int mid = list.size() / 2;
        ArrayList<Vinyl> left = new ArrayList<>(list.subList(0, mid));
        ArrayList<Vinyl> right = new ArrayList<>(list.subList(mid, list.size()));

        left = mergeSort(left);
        right = mergeSort(right);

        return merge(left, right);
    }

    private ArrayList<Vinyl> merge(ArrayList<Vinyl> l, ArrayList<Vinyl> r) {
        ArrayList<Vinyl> result = new ArrayList<>();
        int i = 0, j = 0;

        while (i < l.size() && j < r.size()) {
            if (l.get(i).title.compareToIgnoreCase(r.get(j).title) <= 0) {
                result.add(l.get(i++));
            } else {
                result.add(r.get(j++));
            }
        }
        while (i < l.size()) result.add(l.get(i++));
        while (j < r.size()) result.add(r.get(j++));
        return result;
    }
}