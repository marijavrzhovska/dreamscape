import 'package:flutter/material.dart';

class TravelFormProvider with ChangeNotifier {
  String? fromPlace;
  String? toPlace;
  DateTime? startDate;
  // endDate го оставаме како поле во случај да ти затреба за хотелите подоцна,
  // но го тргаме од задолжителниот услов за летови.
  DateTime? endDate;

  int seniorCount = 0;
  int adultCount = 1; // Ставаме 1 по дифолт за Adult за полесен UX
  int childCount = 0;
  double flightPrice = 0;

  bool taxiChosen = false;
  double taxiPrice = 0;
  String? selectedHotel;

  int? selectedFlightId;
  int? selectedHotelId;
  int? selectedTaxiId;

  void setSelectedHotel(String hotel) {
    selectedHotel = hotel;
    notifyListeners();
  }

  void setSelectedHotelId(int? id) {
    selectedHotelId = id;
    notifyListeners();
  }

  void setSelectedFlightId(int? id) {
    selectedFlightId = id;
    notifyListeners();
  }

  void setSelectedTaxiId(int? id) {
    selectedTaxiId = id;
    notifyListeners();
  }

  void setFromPlace(String value) {
    fromPlace = value;
    notifyListeners();
  }

  void setToPlace(String value) {
    toPlace = value;
    notifyListeners();
  }

  void setStartDate(DateTime date) {
    startDate = date;
    notifyListeners();
  }

  void setEndDate(DateTime? date) {
    endDate = date;
    notifyListeners();
  }

  void setSeniorCount(int value) {
    if (value >= 0) {
      seniorCount = value;
      notifyListeners();
    }
  }

  void setAdultCount(int value) {
    if (value >= 0) {
      adultCount = value;
      notifyListeners();
    }
  }

  void setChildCount(int value) {
    if (value >= 0) {
      childCount = value;
      notifyListeners();
    }
  }

  void setFlightPrice(double price) {
    flightPrice = price;
    notifyListeners();
  }

  void setTaxiChosen(bool chosen) {
    taxiChosen = chosen;
    notifyListeners();
  }

  void setTaxiPrice(double price) {
    taxiPrice = price;
    notifyListeners();
  }

  // ============================================================
  // КЛУЧНАТА ПРОМЕНА Е ТУКА
  // ============================================================
  bool get isFormValid {
    return fromPlace != null &&
        toPlace != null &&
        startDate != null &&
        fromPlace != toPlace; // Додадена заштита за исти градови
  }
}