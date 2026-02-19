import 'dart:convert';
import 'package:http/http.dart' as http;

class ApiService {
  static const String _baseUrl = 'http://localhost:8080/api';

  // ====================== CHAT ======================
  static Future<String> sendChatMessage(String message) async {
    final uri = Uri.parse('$_baseUrl/chat');
    try {
      final response = await http.post(
        uri,
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'message': message}),
      );

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return data['reply'] ?? 'No reply from server';
      } else {
        return 'Server error: ${response.statusCode}';
      }
    } catch (e) {
      return 'Error connecting to server: $e';
    }
  }

  // ====================== USERS ======================
  static Future<Map<String, dynamic>> loginUser(
      String email, String password) async {
    try {
      final response = await http.post(
        Uri.parse('$_baseUrl/users/login'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'email': email, 'password': password}),
      );

      if (response.statusCode == 200) {
        return jsonDecode(response.body);
      } else {
        final error = jsonDecode(response.body);
        throw Exception(error['message'] ?? 'Login failed');
      }
    } catch (e) {
      throw Exception('Network error: $e');
    }
  }

  static Future<UserResponse> registerUser(UserRegistration registration) async {
    try {
      final response = await http.post(
        Uri.parse('$_baseUrl/users/register'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode(registration.toJson()),
      );

      if (response.statusCode == 201) {
        return UserResponse.fromJson(jsonDecode(response.body));
      } else if (response.statusCode == 400) {
        final error = jsonDecode(response.body);
        throw Exception(error['message'] ?? 'Registration failed');
      } else {
        throw Exception('Failed to register: ${response.statusCode}');
      }
    } catch (e) {
      throw Exception('Network error: $e');
    }
  }

  // ====================== FLIGHTS ======================
  // ====================== FLIGHTS (AIRLABS SYNC) ======================

  static Future<void> syncFlights({
    required String depIata,
    required String arrIata,
    required DateTime date,
  }) async {
    // Форматирање на датумот во точен yyyy-mm-dd формат
    // padLeft(2, '0') осигурува дека 3 станува 03, 5 станува 05 итн.
    String year = date.year.toString();
    String month = date.month.toString().padLeft(2, '0');
    String day = date.day.toString().padLeft(2, '0');

    String formattedDate = "$year-$month-$day";

    final uri = Uri.parse('$_baseUrl/flights/sync').replace(
      queryParameters: {
        'departureIata': depIata,
        'arrivalIata': arrIata,
        'flightDate': formattedDate,
      },
    );

    try {
      print("Sending request to: $uri"); // За дебагирање
      final response = await http.post(uri);

      if (response.statusCode != 200) {
        throw Exception('Failed to sync: ${response.statusCode}');
      }
    } catch (e) {
      throw Exception('Network error during sync: $e');
    }
  }

  // 2. Потоа ги земаме зачуваните летови од базата
  static Future<List<Flight>> getAllFlights({int limit = 100}) async {
    final uri = Uri.parse('$_baseUrl/flights'); // Вашиот @GetMapping во контролерот
    final response = await http.get(uri);

    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList.map((json) => Flight.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load flights: ${response.statusCode}');
    }
  }
  static Future<List<Flight>> getFilteredFlights({
    required String depIata,
    required String arrIata,
    required DateTime date,
  }) async {
    String formattedDate = "${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}";

    // 1. ПОПРАВКА: Тргнато /api бидејќи веќе го има во _baseUrl
    // 2. СОВЕТ: Ако користиш Андроид Емулатор, смени localhost во 10.0.2.2 во _baseUrl на почетокот на фајлот
    final uri = Uri.parse('$_baseUrl/flights/search').replace(
      queryParameters: {
        'departureIata': depIata,
        'arrivalIata': arrIata,
        'flightDate': formattedDate,
      },
    );

    print("Fetching from: $uri");

    try {
      final response = await http.get(uri);

      if (response.statusCode == 200) {
        print("SERVER RESPONSE: ${response.body}"); // Ова ќе ни каже дали стига JSON
        List<dynamic> body = jsonDecode(response.body);
        return body.map((item) => Flight.fromJson(item)).toList();
      } else {
        print("Server Error: ${response.statusCode} - ${response.body}");
        throw Exception('Server returned ${response.statusCode}');
      }
    } catch (e) {
      print("Network/Mapping Error: $e");
      throw Exception('Failed to load flights: $e');
    }
  }
  // static Future<List<Flight>> getAllFlights({int limit = 100}) async {
  //   final uri =
  //   Uri.parse('$_baseUrl/flights').replace(queryParameters: {'limit': '$limit'});
  //   final response = await http.get(uri);
  //
  //   if (response.statusCode == 200) {
  //     final decoded = jsonDecode(response.body);
  //     final List<dynamic> jsonList =
  //     decoded is List ? decoded : (decoded['data'] ?? []);
  //     return jsonList.map((json) => Flight.fromJson(json)).toList();
  //   } else {
  //     throw Exception('Failed to load flights: ${response.statusCode}');
  //   }
  // }
  //
  // static Future<List<Flight>> getCheapestFlights({
  //   required String departureIata,
  //   required String arrivalIata,
  //   int limit = 10,
  // }) async {
  //   final uri = Uri.parse('$_baseUrl/flights/cheapest').replace(
  //     queryParameters: {
  //       'departureIata': departureIata,
  //       'arrivalIata': arrivalIata,
  //       'limit': '$limit',
  //     },
  //   );
  //
  //   final response = await http.get(uri);
  //   if (response.statusCode == 200) {
  //     final List<dynamic> jsonList = jsonDecode(response.body);
  //     return jsonList.map((json) => Flight.fromJson(json)).toList();
  //   } else {
  //     throw Exception('Failed to load cheapest flights: ${response.statusCode}');
  //   }
  // }

  // ====================== HOTELS ======================
  static Future<List<Hotel>> getAllHotels() async {
    final response = await http.get(Uri.parse('$_baseUrl/hotels'));
    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList.map((json) => Hotel.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load hotels: ${response.statusCode}');
    }
  }

  static Future<List<Hotel>> getHotelsByCity(String city) async {
    final response = await http.get(Uri.parse('$_baseUrl/hotels/city/$city'));
    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList.map((json) => Hotel.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load hotels: ${response.statusCode}');
    }
  }

  // ====================== TAXIS ======================
  static Future<List<Taxi>> getAllTaxis() async {
    final response = await http.get(Uri.parse('$_baseUrl/taxis'));
    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList.map((json) => Taxi.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load taxis: ${response.statusCode}');
    }
  }

  static Future<List<Taxi>> getCheapestTaxis() async {
    final response = await http.get(Uri.parse('$_baseUrl/taxis/cheapest'));
    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList.map((json) => Taxi.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load cheapest taxis: ${response.statusCode}');
    }
  }

  // ====================== BOOKINGS ======================
  static Future<BookingResponse> createBooking(BookingRequest booking) async {
    final response = await http.post(
      Uri.parse('$_baseUrl/bookings'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(booking.toJson()),
    );

    if (response.statusCode == 201) {
      return BookingResponse.fromJson(jsonDecode(response.body));
    } else if (response.statusCode == 400) {
      final error = jsonDecode(response.body);
      throw Exception(error.values.first ?? 'Validation failed');
    } else {
      throw Exception('Failed to create booking: ${response.statusCode}');
    }
  }

  static Future<List<BookingResponse>> getUserBookings(int userId) async {
    final response = await http.get(Uri.parse('$_baseUrl/bookings/user/$userId'));
    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList.map((json) => BookingResponse.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load bookings: ${response.statusCode}');
    }
  }

  // ====================== AIRPORTS ======================
  static Future<List<Airport>> getAllAirports() async {
    final response = await http.get(Uri.parse('$_baseUrl/airports'));
    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList.map((json) => Airport.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load airports: ${response.statusCode}');
    }
  }

  static Future<List<Airport>> searchAirports(String query) async {
    final response =
    await http.get(Uri.parse('$_baseUrl/airports/search?q=$query'));
    if (response.statusCode == 200) {
      final List<dynamic> jsonList = jsonDecode(response.body);
      return jsonList.map((json) => Airport.fromJson(json)).toList();
    } else {
      throw Exception('Failed to search airports: ${response.statusCode}');
    }
  }
}

// =============== MODELS ===============
class Flight {
  final int id;
  final String flightNumber;
  final String flightIata;
  final String flightDate;
  final String flightStatus;
  final String airlineName;
  final String airlineIata;
  final String departureAirportName;
  final String departureAirportIata;
  final String departureCity;
  final String departureCountry;
  final String arrivalAirportName;
  final String arrivalAirportIata;
  final String arrivalCity;
  final String arrivalCountry;
  final double basePrice;
  final int availableSeats;
  final String imageUrl;
  final int durationMinutes;

  Flight({
    required this.id,
    this.flightNumber = '',
    this.flightIata = '',
    this.flightDate = '',
    this.flightStatus = '',
    this.airlineName = '',
    this.airlineIata = '',
    this.departureAirportName = '',
    this.departureAirportIata = '',
    this.departureCity = '',
    this.departureCountry = '',
    this.arrivalAirportName = '',
    this.arrivalAirportIata = '',
    this.arrivalCity = '',
    this.arrivalCountry = '',
    this.basePrice = 0.0,
    this.availableSeats = 0,
    this.imageUrl = 'assets/images/flight_image.png',
    this.durationMinutes = 120,
  });

  factory Flight.fromJson(Map<String, dynamic> json) {
    return Flight(
      id: json['id'] ?? 0,
      flightNumber: json['flightNumber'] ?? '',
      flightIata: json['flightIata'] ?? '',
      flightDate: json['flightDate'] ?? '',
      flightStatus: json['flightStatus'] ?? '',
      airlineName: json['airlineName'] ?? '',
      airlineIata: json['airlineIata'] ?? '',
      departureAirportName: json['departureAirportName'] ?? '',
      departureAirportIata: json['departureAirportIata'] ?? '',
      departureCity: json['departureCity'] ?? '',
      departureCountry: json['departureCountry'] ?? '',
      arrivalAirportName: json['arrivalAirportName'] ?? '',
      arrivalAirportIata: json['arrivalAirportIata'] ?? '',
      arrivalCity: json['arrivalCity'] ?? '',
      arrivalCountry: json['arrivalCountry'] ?? '',
      basePrice: (json['basePrice'] as num?)?.toDouble() ?? 0.0,
      availableSeats: json['availableSeats'] ?? 0,
      imageUrl: json['imageUrl'] ?? 'assets/images/flight_image.png',
      durationMinutes: json['durationMinutes'] ?? 120,
    );
  }


  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'flightNumber': flightNumber,
      'flightIata': flightIata,
      'flightDate': flightDate,
      'flightStatus': flightStatus,
      'airlineName': airlineName,
      'airlineIata': airlineIata,
      'departureAirportName': departureAirportName,
      'departureAirportIata': departureAirportIata,
      'departureCity': departureCity,
      'departureCountry': departureCountry,
      'arrivalAirportName': arrivalAirportName,
      'arrivalAirportIata': arrivalAirportIata,
      'arrivalCity': arrivalCity,
      'arrivalCountry': arrivalCountry,
      'basePrice': basePrice,
      'availableSeats': availableSeats,
      'imageUrl': imageUrl,
      'durationMinutes': durationMinutes,
    };
  }
}

class Hotel {
  final int id;
  final String name;
  final double pricePerNight;
  final String city;
  final String imageUrl;

  Hotel({
    required this.id,
    required this.name,
    required this.pricePerNight,
    required this.city,
    required this.imageUrl,
  });

  factory Hotel.fromJson(Map<String, dynamic> json) {
    return Hotel(
      id: json['id'] as int,
      name: json['name'] as String,
      pricePerNight: (json['pricePerNight'] as num).toDouble(),
      city: json['city'] as String,
      imageUrl: json['imageUrl'] ?? 'assets/images/hotel_image.png',
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'pricePerNight': pricePerNight,
      'city': city,
      'imageUrl': imageUrl,
    };
  }
}

class Taxi {
  final int id;
  final String provider;
  final String type;
  final double price;
  final String imageUrl;
  final String estimatedTime;

  Taxi({
    required this.id,
    required this.provider,
    required this.type,
    required this.price,
    required this.imageUrl,
    required this.estimatedTime,
  });

  factory Taxi.fromJson(Map<String, dynamic> json) {
    return Taxi(
      id: json['id'] as int,
      provider: json['provider'] as String,
      type: json['type'] as String,
      price: (json['price'] as num).toDouble(),
      imageUrl: json['imageUrl'] ?? 'assets/images/taxi_image.png',
      estimatedTime: json['estimatedTime'] ?? '10-15 min',
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'provider': provider,
      'type': type,
      'price': price,
      'imageUrl': imageUrl,
      'estimatedTime': estimatedTime,
    };
  }
}

class BookingRequest {
  final int flightId;
  final int userId;
  final int? hotelId;
  final int? hotelNights;
  final int? taxiId;
  final int seniorCount;
  final int adultCount;
  final int childCount;
  final String contactEmail;
  final String contactPhone;

  BookingRequest({
    required this.flightId,
    required this.userId,
    this.hotelId,
    this.hotelNights,
    this.taxiId,
    this.seniorCount = 0,
    required this.adultCount,
    this.childCount = 0,
    required this.contactEmail,
    required this.contactPhone,
  });

  Map<String, dynamic> toJson() {
    return {
      'flightId': flightId,
      'userId': userId,
      if (hotelId != null) 'hotelId': hotelId,
      if (hotelNights != null) 'hotelNights': hotelNights,
      if (taxiId != null) 'taxiId': taxiId,
      'seniorCount': seniorCount,
      'adultCount': adultCount,
      'childCount': childCount,
      'contactEmail': contactEmail,
      'contactPhone': contactPhone,
    };
  }
}

class BookingResponse {
  final int id;
  final String bookingReference;
  final String userFullName;
  final String userEmail;
  final double totalPrice;
  final String status;
  final String bookingDate;

  BookingResponse({
    required this.id,
    required this.bookingReference,
    required this.userFullName,
    required this.userEmail,
    required this.totalPrice,
    required this.status,
    required this.bookingDate,
  });

  factory BookingResponse.fromJson(Map<String, dynamic> json) {
    return BookingResponse(
      id: json['id'] as int,
      bookingReference: json['bookingReference'] as String,
      userFullName: json['userFullName'] as String,
      userEmail: json['userEmail'] as String,
      totalPrice: (json['totalPrice'] as num).toDouble(),
      status: json['status'] as String,
      bookingDate: json['bookingDate'] as String,
    );
  }
}

class UserRegistration {
  final String fullName;
  final String email;
  final String password;
  final String? phoneNumber;

  UserRegistration({
    required this.fullName,
    required this.email,
    required this.password,
    this.phoneNumber,
  });

  Map<String, dynamic> toJson() {
    return {
      'fullName': fullName,
      'email': email,
      'password': password,
      if (phoneNumber != null) 'phoneNumber': phoneNumber,
    };
  }
}

class UserResponse {
  final int id;
  final String fullName;
  final String email;
  final String? phoneNumber;
  final bool isActive;
  final String? token;

  UserResponse({
    required this.id,
    required this.fullName,
    required this.email,
    this.phoneNumber,
    required this.isActive,
    this.token,
  });

  factory UserResponse.fromJson(Map<String, dynamic> json) {
    return UserResponse(
      id: json['id'] as int,
      fullName: json['fullName'] as String,
      email: json['email'] as String,
      phoneNumber: json['phoneNumber'] as String?,
      isActive: json['isActive'] as bool,
      token: json['token'] as String?,
    );
  }
}

class Airport {
  final int id;
  final String iataCode;
  final String name;
  final String city;
  final String country;

  Airport({
    required this.id,
    required this.iataCode,
    required this.name,
    required this.city,
    required this.country,
  });

  factory Airport.fromJson(Map<String, dynamic> json) {
    return Airport(
      id: json['id'] as int,
      iataCode: json['iataCode'] as String,
      name: json['name'] as String,
      city: json['city'] as String,
      country: json['country'] as String,
    );
  }
}


