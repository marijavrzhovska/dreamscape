// ignore_for_file: prefer_const_constructors
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../providers/tabProvider.dart';
import '../providers/travelFormProvider.dart';
import '../services/api_service.dart';
import '../widgets/appDrawer.dart';
import '../widgets/logo.dart';

class HotelsPage extends StatefulWidget {
  const HotelsPage({super.key});

  @override
  State<HotelsPage> createState() => _HotelsPageState();
}

class _HotelsPageState extends State<HotelsPage> {
  List<Hotel> hotels = [];
  bool isLoading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    _loadHotels();
  }

  Future<void> _loadHotels() async {
    setState(() {
      isLoading = true;
      error = null;
    });

    try {
      final provider = Provider.of<TravelFormProvider>(context, listen: false);

      final fetchedHotels = provider.toPlace != null
          ? await ApiService.getHotelsByCity(provider.toPlace!)
          : await ApiService.getAllHotels();

      setState(() {
        hotels = fetchedHotels;
        isLoading = false;
      });
    } catch (e) {
      setState(() {
        isLoading = false;
        error = e.toString();
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final travelProvider = Provider.of<TravelFormProvider>(context);

    return Scaffold(
      backgroundColor: Colors.blue[200],
      drawer: const AppDrawer(),
      appBar: AppBar(
        backgroundColor: Colors.blue[200],
        elevation: 0,
        leading: IconButton(
          icon: const Icon(Icons.arrow_back, color: Colors.white, size: 28),
          onPressed: () {
            Provider.of<TabProvider>(context, listen: false).setIndex(1);
          },
        ),
      ),
      body: Column(
        children: [
          const SizedBox(height: 20),
          const LogoWidget(),
          const SizedBox(height: 20),
          const Text(
            "Available Hotels",
            style: TextStyle(
              color: Colors.white,
              fontSize: 22,
              fontWeight: FontWeight.bold,
            ),
          ),
          const SizedBox(height: 16),

          // ================= CONTENT =================
          Expanded(
            child: isLoading
                ? const Center(
              child: CircularProgressIndicator(color: Colors.white),
            )
                : error != null
                ? _errorView()
                : hotels.isEmpty
                ? const Center(
              child: Text(
                "No hotels available.",
                style: TextStyle(color: Colors.white, fontSize: 16),
              ),
            )
                : GridView.builder(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 3, // 3 во ред
                crossAxisSpacing: 10,
                mainAxisSpacing: 10,
                childAspectRatio: 0.85, // Зголемено за помала висина
              ),
              itemCount: hotels.length,
              itemBuilder: (context, index) {
                return HotelCard(
                  hotel: hotels[index],
                  onBook: () {
                    travelProvider.setSelectedHotel(hotels[index].name);
                    Provider.of<TabProvider>(context, listen: false).setIndex(3);
                  },
                );
              },
            ),
          ),

          DontBookHotelButton(),
          const SizedBox(height: 16),
        ],
      ),
    );
  }

  Widget _errorView() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          const Icon(Icons.error_outline, color: Colors.white, size: 48),
          const SizedBox(height: 12),
          Text(
            error!,
            style: const TextStyle(color: Colors.white),
            textAlign: TextAlign.center,
          ),
          const SizedBox(height: 16),
          ElevatedButton(
            onPressed: _loadHotels,
            child: const Text("Retry"),
          )
        ],
      ),
    );
  }
}

// ===================== COMPACT HOTEL CARD =====================
class HotelCard extends StatelessWidget {
  final Hotel hotel;
  final VoidCallback onBook;

  const HotelCard({
    required this.hotel,
    required this.onBook,
    super.key,
  });

  @override
  Widget build(BuildContext context) {
    return Card(
      elevation: 4,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Слика (зазема фиксен дел од картичката)
          Expanded(
            flex: 4,
            child: ClipRRect(
              borderRadius: const BorderRadius.vertical(top: Radius.circular(12)),
              child: Image.network(
                hotel.imageUrl,
                width: double.infinity,
                fit: BoxFit.cover,
                errorBuilder: (context, error, stackTrace) =>
                    Container(color: Colors.grey[300], child: const Icon(Icons.image)),
              ),
            ),
          ),
          // Информации (збиени без вишок простор)
          Padding(
            padding: const EdgeInsets.all(6),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min, // Да зазема само колку што му треба
              children: [
                Text(
                  hotel.name,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(fontSize: 12, fontWeight: FontWeight.bold),
                ),
                Text(
                  "\$${hotel.pricePerNight}",
                  style: const TextStyle(fontSize: 11, color: Colors.blueAccent, fontWeight: FontWeight.w600),
                ),
                const SizedBox(height: 4),
                SizedBox(
                  width: double.infinity,
                  height: 26, // Намалена висина на копчето
                  child: ElevatedButton(
                    onPressed: onBook,
                    style: ElevatedButton.styleFrom(
                      backgroundColor: Colors.pinkAccent,
                      padding: EdgeInsets.zero,
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(6),
                      ),
                    ),
                    child: const Text(
                      "Book",
                      style: TextStyle(color: Colors.white, fontSize: 11),
                    ),
                  ),
                )
              ],
            ),
          )
        ],
      ),
    );
  }
}

// ===================== SKIP HOTEL =====================
class DontBookHotelButton extends StatelessWidget {
  const DontBookHotelButton({super.key});

  @override
  Widget build(BuildContext context) {
    final provider = Provider.of<TravelFormProvider>(context, listen: false);

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: SizedBox(
        width: double.infinity,
        child: ElevatedButton(
          onPressed: () {
            provider.setSelectedHotel('');
            Provider.of<TabProvider>(context, listen: false).setIndex(3);
          },
          style: ElevatedButton.styleFrom(
            backgroundColor: Colors.pinkAccent,
            padding: const EdgeInsets.symmetric(vertical: 16),
            shape:
            RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
          ),
          child: const Text(
            "Don't book hotel",
            style: TextStyle(fontSize: 18, color: Colors.white),
          ),
        ),
      ),
    );
  }
}