import 'package:dream_scape/main.dart';
import '../providers/tabProvider.dart';
import 'package:dream_scape/pages/loginPage.dart';
import 'package:dream_scape/pages/registerPage.dart';
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../widgets/logo.dart';
import '../providers/travelFormProvider.dart';
import '../providers/auth_provider.dart';
import '../services/api_service.dart';

class HomePage extends StatelessWidget {
  const HomePage({super.key});

  // Мапа со 30 најголеми аеродроми во САД (City -> IATA)
  static const Map<String, String> usaAirports = {
    'Atlanta': 'ATL',
    'Dallas/Fort Worth': 'DFW',
    'Denver': 'DEN',
    'Chicago (O\'Hare)': 'ORD',
    'Los Angeles': 'LAX',
    'Charlotte': 'CLT',
    'Orlando': 'MCO',
    'Las Vegas': 'LAS',
    'Phoenix': 'PHX',
    'Miami': 'MIA',
    'Seattle': 'SEA',
    'Houston (Bush)': 'IAH',
    'New York (JFK)': 'JFK',
    'New York (Newark)': 'EWR',
    'San Francisco': 'SFO',
    'Minneapolis': 'MSP',
    'Detroit': 'DTW',
    'Boston': 'BOS',
    'Philadelphia': 'PHL',
    'St. Louis': 'STL',
    'Baltimore': 'BWI',
    'Salt Lake City': 'SLC',
    'San Diego': 'SAN',
    'Washington (Dulles)': 'IAD',
    'Washington (Reagan)': 'DCA',
    'Tampa': 'TPA',
    'Nashville': 'BNA',
    'Austin': 'AUS',
    'Chicago (Midway)': 'MDW',
    'Honolulu': 'HNL',
  };

  // Ги земаме само имињата на градовите за паѓачкото мени
  List<String> get places => usaAirports.keys.toList()..sort();

  Future<void> pickDate(BuildContext context, bool isStartDate) async {
    final provider = Provider.of<TravelFormProvider>(context, listen: false);
    DateTime now = DateTime.now();
    DateTime? initialDate = isStartDate
        ? (provider.startDate ?? now)
        : (provider.endDate ?? provider.startDate ?? now);
    DateTime? firstDate = isStartDate ? now : (provider.startDate ?? now);

    DateTime? pickedDate = await showDatePicker(
      context: context,
      initialDate: initialDate,
      firstDate: firstDate,
      lastDate: DateTime(2100),
    );

    if (pickedDate != null) {
      if (isStartDate) {
        provider.setStartDate(pickedDate);
        if (provider.endDate != null &&
            provider.endDate!.isBefore(pickedDate)) {
          provider.setEndDate(null);
        }
      } else {
        provider.setEndDate(pickedDate);
      }
    }
  }

  Future<void> _handleSearch(BuildContext context) async {
    final provider = Provider.of<TravelFormProvider>(context, listen: false);
    final authProvider = Provider.of<AuthProvider>(context, listen: false);
    final tabProvider = Provider.of<TabProvider>(context, listen: false);

    // 1. Проверка за најава
    if (!authProvider.isLoggedIn) {
      bool registered = await Navigator.push<bool>(
        context,
        MaterialPageRoute(builder: (_) => const RegisterPage()),
      ) ?? false;
      if (!registered) return;

      bool loggedIn = await Navigator.push<bool>(
        context,
        MaterialPageRoute(builder: (_) => const LoginPage()),
      ) ?? false;
      if (!loggedIn) return;
    }

    // 2. Земање IATA код според избраниот град
    String? depIata = usaAirports[provider.fromPlace];
    String? arrIata = usaAirports[provider.toPlace];

    if (depIata == null || arrIata == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Please select valid USA cities')),
      );
      return;
    }

    // 3. Loading индикатор додека трае синхронизацијата со AirLabs
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => const Center(
        child: CircularProgressIndicator(color: Colors.white),
      ),
    );

    try {
      // 4. Повик до бекендот за синхронизација
      await ApiService.syncFlights(
        depIata: depIata,
        arrIata: arrIata,
        date: provider.startDate!,
      );

      if (context.mounted) {
        Navigator.pop(context); // ЗАДОЛЖИТЕЛНО го затвораме loading дијалогот

        // Го префрламе корисникот на табот со летови
        tabProvider.setIndex(1);
      }
    } catch (e) {
      // АКО СЛУЧИ ГРЕШКА:
      if (context.mounted) {
        Navigator.pop(context); // Го затвораме loading дијалогот за да не „заглави“ екранот

        // Му покажуваме на корисникот што тргна наопаку
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Sync failed: $e'),
            backgroundColor: Colors.redAccent,
          ),
        );
      }
      print("Грешка при синхронизација: $e");
    }
  }

  @override
  Widget build(BuildContext context) {
    return Consumer<TravelFormProvider>(
      builder: (context, provider, child) {
        return Scaffold(
          backgroundColor: Colors.blue[200],
          body: Center(
            child: SingleChildScrollView(
              child: Column(
                children: [
                  const SizedBox(height: 32),
                  const LogoWidget(),
                  const SizedBox(height: 24),
                  Container(
                    width: 340,
                    padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 24),
                    decoration: BoxDecoration(
                      color: const Color.fromRGBO(253, 177, 224, 1.0),
                      borderRadius: BorderRadius.circular(20),
                      boxShadow: const [
                        BoxShadow(color: Colors.black12, blurRadius: 10, offset: Offset(0, 2)),
                      ],
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Center(
                          child: Text(
                            'USA Travel Reservation',
                            style: TextStyle(
                              fontSize: 22,
                              fontWeight: FontWeight.w700,
                              color: Colors.lightBlueAccent,
                              letterSpacing: 1.2,
                            ),
                          ),
                        ),
                        const SizedBox(height: 18),
                        const _FormLabel('Departure City:'),
                        _InputField(
                          child: DropdownButtonFormField<String>(
                            isExpanded: true, // За долгите имиња да не излегуваат
                            value: provider.fromPlace,
                            hint: const Text('Select Departure'),
                            items: places.map((place) => DropdownMenuItem(
                                value: place,
                                child: Text(place, style: const TextStyle(fontSize: 14))
                            )).toList(),
                            onChanged: (value) => provider.setFromPlace(value!),
                            decoration: _inputDecoration(),
                          ),
                        ),
                        const SizedBox(height: 14),
                        const _FormLabel('Destination City:'),
                        _InputField(
                          child: DropdownButtonFormField<String>(
                            isExpanded: true,
                            value: provider.toPlace,
                            hint: const Text('Select Destination'),
                            items: places.map((place) => DropdownMenuItem(
                                value: place,
                                child: Text(place, style: const TextStyle(fontSize: 14))
                            )).toList(),
                            onChanged: (value) => provider.setToPlace(value!),
                            decoration: _inputDecoration(),
                          ),
                        ),
                        const SizedBox(height: 14),
                        const _FormLabel('Travel Date:'),
                        _InputField(
                          child: InkWell(
                            onTap: () => pickDate(context, true),
                            child: InputDecorator(
                              decoration: _inputDecoration(),
                              child: Text(
                                provider.startDate != null
                                    ? '${provider.startDate!.month}/${provider.startDate!.day}/${provider.startDate!.year}'
                                    : 'mm/dd/yyyy',
                                style: const TextStyle(fontSize: 16, color: Colors.black87),
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(height: 26),
                        SizedBox(
                          width: double.infinity,
                          child: ElevatedButton(
                            onPressed: provider.isFormValid ? () => _handleSearch(context) : null,
                            style: ElevatedButton.styleFrom(
                              backgroundColor: const Color.fromARGB(255, 133, 176, 232),
                              padding: const EdgeInsets.symmetric(vertical: 15),
                              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(13)),
                              elevation: 0,
                            ),
                            child: const Text('Search Flights', style: TextStyle(fontSize: 18, color: Colors.white)),
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 40),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}

class _FormLabel extends StatelessWidget {
  final String label;
  const _FormLabel(this.label);
  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.only(left: 2, bottom: 7),
    child: Text(label, style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w600, color: Colors.black87)),
  );
}

class _InputField extends StatelessWidget {
  final Widget child;
  const _InputField({required this.child});
  @override
  Widget build(BuildContext context) => SizedBox(width: double.infinity, child: child);
}

InputDecoration _inputDecoration() {
  return InputDecoration(
    border: OutlineInputBorder(borderSide: BorderSide(color: Colors.blue.shade100), borderRadius: BorderRadius.circular(12)),
    filled: true,
    fillColor: Colors.white,
    contentPadding: const EdgeInsets.symmetric(vertical: 12, horizontal: 12),
  );
}