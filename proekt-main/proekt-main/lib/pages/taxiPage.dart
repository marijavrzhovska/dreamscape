import 'package:flutter/material.dart';
import '../providers/tabProvider.dart';
import 'package:provider/provider.dart';
import '../services/api_service.dart';
import '../widgets/logo.dart';
import '../providers/travelFormProvider.dart';
import '../main.dart';

class TaxiPage extends StatefulWidget {
  const TaxiPage({super.key});

  @override
  State<TaxiPage> createState() => _TaxiPageState();
}

class _TaxiPageState extends State<TaxiPage> {
  List<Taxi> taxis = [];
  bool isLoading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    _loadTaxis();
  }

  Future<void> _loadTaxis() async {
    setState(() {
      isLoading = true;
      error = null;
    });
    try {
      final fetchedTaxis = await ApiService.getAllTaxis();
      setState(() {
        taxis = fetchedTaxis;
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
    final tabProvider = Provider.of<TabProvider>(context, listen: false);

    return Consumer<TravelFormProvider>(
      builder: (context, provider, _) {
        return Scaffold(
          backgroundColor: Colors.blue[200],
          appBar: AppBar(
            backgroundColor: Colors.blue[200],
            elevation: 0,
            leading: IconButton(
              icon: const Icon(Icons.arrow_back, color: Colors.white, size: 28),
              onPressed: () {
                tabProvider.setIndex(2); // Back to HotelsPage
              },
            ),
          ),
          body: Column(
            children: [
              const SizedBox(height: 20),
              const LogoWidget(),
              const SizedBox(height: 20),
              const Text(
                'Available Taxis',
                style: TextStyle(
                  fontSize: 22,
                  fontWeight: FontWeight.bold,
                  color: Colors.white,
                ),
              ),
              const SizedBox(height: 16),

              // ================= GRID CONTENT =================
              Expanded(
                child: isLoading
                    ? const Center(child: CircularProgressIndicator(color: Colors.white))
                    : error != null
                    ? _errorView()
                    : taxis.isEmpty
                    ? const Center(
                    child: Text('No taxis found.',
                        style: TextStyle(color: Colors.white, fontSize: 18)))
                    : GridView.builder(
                  padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                    crossAxisCount: 3, // 3 таксиња во ред
                    crossAxisSpacing: 10,
                    mainAxisSpacing: 10,
                    childAspectRatio: 0.72, // Пропорција за компактност
                  ),
                  itemCount: taxis.length,
                  itemBuilder: (context, index) {
                    final taxi = taxis[index];
                    return TaxiGridCard(
                      taxi: taxi,
                      onBook: () {
                        provider.setTaxiChosen(true);
                        provider.setTaxiPrice(taxi.price);
                        tabProvider.setIndex(4); // ReceiptPage
                      },
                    );
                  },
                ),
              ),

              // ================= SKIP BUTTON =================
              Padding(
                padding: const EdgeInsets.all(16.0),
                child: SizedBox(
                  width: double.infinity,
                  child: ElevatedButton(
                    onPressed: () {
                      provider.setTaxiChosen(false);
                      provider.setTaxiPrice(0);
                      tabProvider.setIndex(4);
                    },
                    style: ElevatedButton.styleFrom(
                      backgroundColor: const Color.fromRGBO(253, 177, 224, 1.0),
                      padding: const EdgeInsets.symmetric(vertical: 16),
                      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
                    ),
                    child: const Text(
                      'No Taxi',
                      style: TextStyle(fontSize: 18, color: Colors.white),
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 10),
            ],
          ),
        );
      },
    );
  }

  Widget _errorView() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Text('Error: $error', style: const TextStyle(color: Colors.white)),
          ElevatedButton(onPressed: _loadTaxis, child: const Text('Retry')),
        ],
      ),
    );
  }
}

// ===================== COMPACT TAXI CARD =====================
class TaxiGridCard extends StatelessWidget {
  final Taxi taxi;
  final VoidCallback onBook;

  const TaxiGridCard({required this.taxi, required this.onBook, super.key});

  @override
  Widget build(BuildContext context) {
    return Card(
      elevation: 4,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Expanded(
            flex: 4,
            child: ClipRRect(
              borderRadius: const BorderRadius.vertical(top: Radius.circular(12)),
              child: Image.network(
                taxi.imageUrl,
                width: double.infinity,
                fit: BoxFit.cover,
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.all(6),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  taxi.provider,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(fontSize: 12, fontWeight: FontWeight.bold),
                ),
                Text(
                  '\$${taxi.price.toStringAsFixed(0)}',
                  style: const TextStyle(
                    fontSize: 11,
                    color: Color.fromRGBO(253, 177, 224, 1.0),
                    fontWeight: FontWeight.bold,
                  ),
                ),
                Text(
                  taxi.estimatedTime,
                  style: const TextStyle(fontSize: 10, color: Colors.grey),
                ),
                const SizedBox(height: 4),
                SizedBox(
                  width: double.infinity,
                  height: 26,
                  child: ElevatedButton(
                    onPressed: onBook,
                    style: ElevatedButton.styleFrom(
                      backgroundColor: const Color.fromRGBO(253, 177, 224, 1.0),
                      padding: EdgeInsets.zero,
                      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(6)),
                    ),
                    child: const Text('Book', style: TextStyle(color: Colors.white, fontSize: 11)),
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